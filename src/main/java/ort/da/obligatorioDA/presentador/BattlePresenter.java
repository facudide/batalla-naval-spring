package ort.da.obligatorioDA.presentador;

import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ort.da.obligatorioDA.dtos.BattleViewDto;
import ort.da.obligatorioDA.dtos.EnemyOceanDto;
import ort.da.obligatorioDA.dtos.InicializarDto;
import ort.da.obligatorioDA.dtos.OceanDto;
import ort.da.obligatorioDA.dtos.ValorDto;
import ort.da.obligatorioDA.exceptions.BattleException;
import ort.da.obligatorioDA.model.Battle;
import ort.da.obligatorioDA.model.Facade;
import ort.da.obligatorioDA.observer.Observable;
import ort.da.obligatorioDA.observer.Observer;

// CU03: uno por sesión. Observa la batalla que está mirando y le empuja a su navegador cada ronda,
// de cualquier sesión. No decide nada del juego: los errores salen del modelo.
@RestController
@RequestMapping("/Battle")
@Scope("session")
public class BattlePresenter implements Observer {
    private static final String LOBBY_PAGE = "/";
    private static final String OWN_WATERS_CLICK = "/Battle/clickPropio";
    private static final String ENEMY_WATERS_CLICK = "/Battle/clickEnemigo";

    private final Facade facade;
    private final BrowserConnection connection;
    private Battle battle;
    // la ronda que se le mostró a esta vista: se manda con el disparo para que el modelo
    // rechace uno viejo. BattleShipBoard solo manda las coordenadas, por eso se guarda acá.
    private int shownRound;

    public BattlePresenter(Facade facade, BrowserConnection connection) {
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
        stopObserving(); // si la sesión miraba otra batalla, deja de recibir sus avisos
        battle = facade.findBattle(place);
        battle.addObserver(this);
        return screen();
    }

    @PostMapping("/vistaCerrada")
    public void vistaCerrada() {
        stopObserving();
    }

 
    @PostMapping("/clickEnemigo")
    public Commands clickEnemigo(@RequestParam int coordenadaVertical,
            @RequestParam int coordenadaHorizontal) throws BattleException {
        battle.playRound(shownRound, coordenadaVertical, coordenadaHorizontal);
        return screen();
    }

    @PostMapping("/clickPropio")
    public void clickPropio(@RequestParam int coordenadaVertical,
            @RequestParam int coordenadaHorizontal) throws BattleException {
        battle.shootOwnWaters();
    }

    // la batalla queda en pausa tal cual: no hay nada que hacer en el modelo
    @PostMapping("/volver")
    public Commands volver() {
        return Commands.create(new Command("navegar", LOBBY_PAGE));
    }

    @Override
    public void update(Observable source, Object event) {
        connection.sendJson(screen());
    }

    private void stopObserving() {
        if (battle != null) {
            battle.removeObserver(this);
        }
    }

    // Lo mismo en vistaConectada, en las respuestas y en update. "inicializar" va antes que los tableros.
    private Commands screen() {
        shownRound = battle.getRoundNumber();
        BattleViewDto view = new BattleViewDto(battle);
        Commands commands = Commands.create(battleData(view), initialize());
        addOwnWaters(commands);
        addEnemyWaters(commands);
        commands.add(enemyCasualties(view));
        return commands;
    }

    private Command battleData(BattleViewDto view) {
        return new Command("datosBatalla", view);
    }

    // siempre las dos URLs, así un click inválido también llega al servidor y el modelo responde el error
    private Command initialize() {
        return new Command("inicializar", new InicializarDto(battle.getRows(), battle.getColumns(),
                OWN_WATERS_CLICK, ENEMY_WATERS_CLICK));
    }

    private void addOwnWaters(Commands commands) {
        for (ValorDto cell : new OceanDto(battle.getHumanOcean()).getCells()) {
            commands.add(new Command("mostrarAguasPropias", cell));
        }
    }

    private void addEnemyWaters(Commands commands) {
        for (ValorDto cell : new EnemyOceanDto(battle.getMachineOcean()).getCells()) {
            commands.add(new Command("mostrarAguasEnemigas", cell));
        }
    }

    private Command enemyCasualties(BattleViewDto view) {
        return new Command("bajasEnemigas", view.getEnemyCasualties());
    }
}
