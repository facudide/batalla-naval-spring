# ⚓ Batalla Naval — Spring Boot + MVP

![Demo: dos sesiones sincronizadas en tiempo real](docs/capturas/demo.gif)

Aplicación web de batalla naval contra la máquina, desarrollada como obligatorio de **Diseño de Aplicaciones** (Universidad ORT Uruguay, 2026). El foco del proyecto está en el **diseño orientado a objetos**: experto, división lógica en capas y polimorfismo con patrones de diseño.

Permite crear batallas configurando tablero, flota y táctica de la máquina, desplegar los barcos, jugar por rondas y seguir el estado de todas las batallas desde una sala de operaciones que se actualiza en tiempo real.

## Capturas

| Sala de Operaciones | Nueva batalla |
|---|---|
| ![Sala de Operaciones](docs/capturas/sala.png) | ![Nueva batalla](docs/capturas/nueva-batalla.png) |

| Despliegue | Combate |
|---|---|
| ![Despliegue](docs/capturas/despliegue.png) | ![Combate](docs/capturas/combate.png) |

## Funcionalidades

- **Sala de Operaciones**: lista de batallas con su estado, totales de ganadas y perdidas y porcentaje de éxito de la campaña. Se actualiza sola cuando cambia cualquier batalla.
- **Nueva batalla**: lugar, tamaño del océano, cantidad de barcos por tipo y táctica de la máquina.
- **Despliegue**: ubicación de los barcos sobre el tablero, horizontal o vertical, con validación de posiciones.
- **Combate por rondas**: el jugador dispara y la máquina responde según su táctica, hasta que una flota queda hundida.
- **Varias sesiones a la vez**: dos pestañas abiertas sobre la misma batalla se sincronizan.

## Diseño

Arquitectura **MVP (Modelo – Vista – Presentador)**: las vistas son HTML + JS estáticos, los presentadores son controladores Spring y el modelo no conoce nada de la web.

| Patrón | Dónde | Para qué |
|---|---|---|
| **State** | `BattleState` → `PreparationState`, `CombatState`, `WonState`, `LostState` | Cada estado decide qué operaciones se pueden hacer (desplegar, librar batalla, jugar ronda) |
| **Strategy** | `Tactic` → `Sequential`, `Spiral`, `HuntAndAttack` | La táctica de disparo de la máquina es intercambiable |
| **Factory** | `TacticFactory` | Crea la táctica a partir del tipo elegido |
| **Observer** | `Observable` / `Observer` | El modelo avisa los cambios y los presentadores refrescan las vistas |
| **Facade + Singleton** | `Facade` | Único punto de entrada al modelo; delega en `BattleSystem` y `SetupSystem` |
| **Command** | `Command` / `Commands` | Contrato único de respuesta del backend hacia las vistas |

Las vistas se actualizan en tiempo real con **Server-Sent Events (SSE)**.

```
src/main/java/ort/da/obligatorioDA/
├── model/        Dominio: batallas, océanos, flotas, estados y tácticas
├── presentador/  Presentadores (controladores REST + SSE)
├── observer/     Implementación del patrón Observer
├── dtos/         Objetos que se envían a las vistas
├── exceptions/   Excepción de dominio y manejador global
└── config/       Registro de la Fachada como bean de Spring
src/main/resources/static/   Vistas (HTML, CSS, JS)
diagramas/                   Diagramas UML (Astah)
```

### Diagramas

En `diagramas/` están el modelo conceptual y los diagramas de diseño del modelo y de los presentadores, hechos con [Astah](https://astah.net/).

<!-- Exportar desde Astah (File → Export Image) y descomentar:
![Modelo conceptual](diagramas/diagrama-conceptual.png)
![Diseño del modelo](diagramas/diagrama-diseno-modelo.png)
![Diseño del presentador](diagramas/diagrama-diseno-presentador.png)
-->

## Tecnologías

- Java 25
- Spring Boot 4.1 (Web MVC)
- Lombok
- HTML, CSS y JavaScript sin frameworks
- Maven (con wrapper incluido)

## Cómo ejecutarlo

Requisito: **JDK 25**. No hace falta tener Maven instalado.

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Después abrir <http://localhost:8080>.

Al arrancar se precargan cuatro batallas, una en cada estado (*Atlántico* en preparación, *Pacífico* en combate, *Índico* ganada y *Ártico* perdida), para poder probar todo sin crear nada.

## Supuestos y mejoras posibles

- El porcentaje de éxito se calcula sobre las batallas terminadas (ganadas + perdidas).
- Durante el despliegue no se puede deshacer un barco ya ubicado.
- No se contempla el caso de dos jugadores disparando exactamente al mismo tiempo en la misma batalla.
- Si se deja vacío un campo numérico al crear una batalla, el mensaje de error es genérico.

## Autores

- **Facundo Dide**
- **Germán Soto Vodanovich**

Las vistas se generaron con un agente de front-end que brindó el docente; el diseño y el código del modelo y de los presentadores son nuestros.
