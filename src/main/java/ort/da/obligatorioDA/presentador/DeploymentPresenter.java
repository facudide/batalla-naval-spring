package ort.da.obligatorioDA.presentador;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ort.da.obligatorioDA.dtos.InicializarDto;
import ort.da.obligatorioDA.dtos.OceanDto;
import ort.da.obligatorioDA.dtos.ShipTypeDto;
import ort.da.obligatorioDA.dtos.ValorDto;
import ort.da.obligatorioDA.exceptions.BattleException;
import ort.da.obligatorioDA.model.Battle;
import ort.da.obligatorioDA.model.Facade;
import ort.da.obligatorioDA.model.Orientation;
import ort.da.obligatorioDA.model.ShipType;
import ort.da.obligatorioDA.observer.Observable;
import ort.da.obligatorioDA.observer.Observer;

// CU02 paso 2 "Desplegando la Flota". Uno por sesión: observa la batalla que se despliega.
@RestController
@RequestMapping("/Deployment")
@Scope("session")
public class DeploymentPresenter implements Observer {
    private static final String BATTLE_PAGE = "/batalla.html"; // supuesto: la letra no fija el nombre
    private static final String LOBBY_PAGE = "/";
    private static final String OWN_CLICK_URL = "/Deployment/clickPropio";
    private static final String ENEMY_CLICK_URL = "/Deployment/clickEnemigo";

    private final Facade facade;
    private final BrowserConnection connection;
    private Battle battle;
    // es lo que está marcado en esta pantalla, no un dato del juego: cada navegador tiene el suyo
    private Orientation orientation = Orientation.Horizontal;

    public DeploymentPresenter(Facade facade, BrowserConnection connection) {
        this.facade = facade;
        this.connection = connection;
    }

    @GetMapping("/registrarSSE")
    public SseEmitter registrarSSE() {
        connection.connect();
        return connection.getEmitter();
    }

    @PostMapping("/vistaConectada")
    public Commands vistaConectada(@SessionAttribute("batalla") String place) throws BattleException {
        stopObserving(); // si en esta sesión ya miraba otra batalla
        battle = facade.findBattle(place);
        battle.addObserver(this);
        orientation = Orientation.Horizontal; // la letra: horizontal seleccionado por defecto
        return deploymentCommands();
    }

    @PostMapping("/vistaCerrada")
    public void vistaCerrada() {
        stopObserving();
    }

    // no responde nada: la batalla avisa y la vista se redibuja por SSE, igual que en las otras sesiones
    @PostMapping("/clickPropio")
    public void clickPropio(@RequestParam int coordenadaVertical,
            @RequestParam int coordenadaHorizontal) throws BattleException {
        battle.deployShip(coordenadaVertical, coordenadaHorizontal, orientation);
    }

    @PostMapping("/clickEnemigo")
    public void clickEnemigo(@RequestParam int coordenadaVertical,
            @RequestParam int coordenadaHorizontal) throws BattleException {
        battle.deployShipInEnemyWaters();
    }

    @PostMapping("/cambiarOrientacion")
    public Commands cambiarOrientacion(@RequestParam String orientacion) {
        orientation = Orientation.valueOf(orientacion);
        return Commands.create(legend());
    }

    @PostMapping("/librarBatalla")
    public Commands librarBatalla() throws BattleException {
        battle.startCombat();
        return Commands.create(goToBattle());
    }

    @PostMapping("/volver")
    public Commands volver() {
        return Commands.create(new Command("navegar", LOBBY_PAGE));
    }

    // otra sesión (o esta) ubicó un barco o libró la batalla: se manda todo de nuevo
    @Override
    public void update(Observable source, Object event) {
        Commands commands = deploymentCommands();
        // si otra sesión libró la batalla, esta pantalla también pasa a la batalla
        if (event == Battle.Events.STATE_CHANGED) {
            commands.add(goToBattle());
        }
        connection.sendJson(commands);
    }

    private void stopObserving() {
        if (battle != null) {
            battle.removeObserver(this);
        }
    }

    private Commands deploymentCommands() {
        Commands commands = Commands.create(place(), initialize());
        for (ValorDto cell : new OceanDto(battle.getHumanOcean()).getCells()) {
            commands.add(new Command("mostrarAguasPropias", cell));
        }
        return commands.add(pendingShips(), legend());
    }

    private Command goToBattle() {
        return new Command("navegar", BATTLE_PAGE);
    }

    private Command place() {
        return new Command("lugar", battle.getPlace());
    }

    // se mandan las dos URLs: el click en aguas enemigas tiene que llegar al servidor para dar el error
    private Command initialize() {
        return new Command("inicializar", new InicializarDto(battle.getRows(), battle.getColumns(),
                OWN_CLICK_URL, ENEMY_CLICK_URL));
    }

    private Command pendingShips() {
        List<ShipTypeDto> dtos = new ArrayList<>();
        for (ShipType shipType : battle.getPendingShips()) {
            dtos.add(new ShipTypeDto(shipType));
        }
        return new Command("barcosPendientes", dtos);
    }

    // textos de la letra: "Posicione su destructor en forma vertical" / "Batalla preparada"
    private Command legend() {
        List<ShipType> pending = battle.getPendingShips();
        if (pending.isEmpty()) {
            return new Command("leyenda", "Batalla preparada");
        }
        return new Command("leyenda", "Posicione su " + pending.get(0).getName().toLowerCase()
                + " en forma " + orientation.name().toLowerCase());
    }
}
