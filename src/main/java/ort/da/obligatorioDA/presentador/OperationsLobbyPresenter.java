package ort.da.obligatorioDA.presentador;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ort.da.obligatorioDA.dtos.BattleDto;
import ort.da.obligatorioDA.dtos.OperationsLobbyDto;
import ort.da.obligatorioDA.model.Battle;
import ort.da.obligatorioDA.model.Facade;
import ort.da.obligatorioDA.observer.Observable;
import ort.da.obligatorioDA.observer.Observer;

// Uno por sesión: observa al sistema de batallas y le empuja los cambios a su navegador.
@RestController
@RequestMapping("/OperationsLobby")
@Scope("session")
public class OperationsLobbyPresenter implements Observer {
    private static final String NEW_BATTLE_PAGE = "/crearBatalla.html"; // supuesto: la letra no fija el nombre
    private static final String DEPLOY_PAGE = "/despliegue.html"; // supuesto: la letra no fija el nombre
    private static final String BATTLE_PAGE = "/batalla.html"; // supuesto: la letra no fija el nombre

    private final Facade facade;
    private final BrowserConnection connection;
    private List<Battle> battles;

    public OperationsLobbyPresenter(Facade facade, BrowserConnection connection) {
        this.facade = facade;
        this.connection = connection;
    }

    @GetMapping("/registrarSSE")
    public SseEmitter registrarSSE() {
        connection.connect();
        return connection.getEmitter();
    }

    @PostMapping("/vistaConectada")
    public Commands vistaConectada() {
        facade.addBattleObserver(this);
        return lobbyCommands();
    }

    @PostMapping("/vistaCerrada")
    public void vistaCerrada() {
        facade.removeBattleObserver(this);
    }

    @PostMapping("/iniciarNuevaBatalla")
    public Commands iniciarNuevaBatalla() {
        return Commands.create(new Command("navegar", NEW_BATTLE_PAGE));
    }

    @PostMapping("/entrar")
    public Commands entrar(HttpSession session, @RequestParam int posBatalla) {
        Battle battle = battles.get(posBatalla);
        session.setAttribute("batalla", battle.getPlace());
        if (battle.isInPreparation()) {
            return Commands.create(goToDeployment());
        }
        return Commands.create(goToBattle());
    }

    // el modelo avisa que algo cambió: se vuelve a leer todo y se manda lo mismo que en vistaConectada
    @Override
    public void update(Observable source, Object event) {
        connection.sendJson(lobbyCommands());
    }

    private Commands lobbyCommands() {
        return Commands.create(summary(), battleList());
    }

    private Command summary() {
        return new Command("resumen",
                new OperationsLobbyDto(facade.wonCount(), facade.lostCount(), facade.finishedCount(),
                        facade.successRate()));
    }

    private Command battleList() {
        battles = facade.getBattles();
        List<BattleDto> dtos = new ArrayList<>();
        for (Battle battle : battles) {
            dtos.add(new BattleDto(battle));
        }
        return new Command("batallas", dtos);
    }

    private Command goToDeployment() {
        return new Command("navegar", DEPLOY_PAGE);
    }

    private Command goToBattle() {
        return new Command("navegar", BATTLE_PAGE);
    }
}
