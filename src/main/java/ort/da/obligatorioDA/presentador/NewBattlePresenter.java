package ort.da.obligatorioDA.presentador;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ort.da.obligatorioDA.dtos.ShipTypeDto;
import ort.da.obligatorioDA.dtos.TacticDto;
import ort.da.obligatorioDA.exceptions.BattleException;
import ort.da.obligatorioDA.model.Battle;
import ort.da.obligatorioDA.model.Facade;
import ort.da.obligatorioDA.model.ShipType;
import ort.da.obligatorioDA.model.TacticType;

// CU02 paso 1. No observa nada: hasta "Continuar" no existe ninguna batalla (letra).
@RestController
@RequestMapping("/NewBattle")
@Scope("session")
public class NewBattlePresenter {
    private static final String DEPLOY_PAGE = "/despliegue.html"; // supuesto: la letra no fija el nombre
    private static final String LOBBY_PAGE = "/";

    private final Facade facade;

    public NewBattlePresenter(Facade facade) {
        this.facade = facade;
    }

    @PostMapping("/vistaConectada")
    public Commands vistaConectada() {
        return Commands.create(tactics(), shipTypes());
    }

    // no hay observador que desregistrar; existe porque la vista lo llama al cerrarse
    @PostMapping("/vistaCerrada")
    public void vistaCerrada() {
    }

    // posTactica y cantidades vienen en el orden de las listas que mandó vistaConectada.
    // Todas las validaciones las hace el modelo; si falla, la BattleException llega como 299.
    @PostMapping("/continuar")
    public Commands continuar(HttpSession session, @RequestParam String lugar,
            @RequestParam int posTactica, @RequestParam int filas, @RequestParam int columnas,
            @RequestParam List<Integer> cantidades) throws BattleException {
        Battle battle = facade.createBattle(lugar, posTactica, filas, columnas, cantidades);
        session.setAttribute("batalla", battle.getPlace()); // el mismo atributo que guarda la Sala al "Entrar"
        return Commands.create(new Command("navegar", DEPLOY_PAGE));
    }

    @PostMapping("/volver")
    public Commands volver() {
        return Commands.create(new Command("navegar", LOBBY_PAGE));
    }

    private Command tactics() {
        List<TacticDto> dtos = new ArrayList<>();
        for (TacticType tacticType : facade.getTactics()) {
            dtos.add(new TacticDto(tacticType));
        }
        return new Command("tacticas", dtos);
    }

    private Command shipTypes() {
        List<ShipTypeDto> dtos = new ArrayList<>();
        for (ShipType shipType : facade.getShipTypes()) {
            dtos.add(new ShipTypeDto(shipType));
        }
        return new Command("tiposDeBarco", dtos);
    }
}
