import dispatcher from '/CommandDispatcher.js';
import SSECommandDispatcher from '/SSECommandDispatcher.js';
import BattleShipBoard from '/BattleShipBoard.js';

// Vista pasiva: muestra lo que manda el presentador y le pasa lo que hace el usuario.
// No valida nada: los errores los informa el servidor (onException).

const listaBarcos = document.getElementById('listaBarcos');

const view = dispatcher.registerView('despliegue', {
  urlInicio: '/Deployment/vistaConectada',
  urlCierre: '/Deployment/vistaCerrada',
  onError: (status, texto) => mostrarMensaje(`Error ${status}: ${texto}`),
  onException: (msg) => mostrarMensaje(msg)
});

// El tablero se crea antes de startView: él mismo maneja inicializar y mostrarAguasPropias
// Sin anchoMaximo/altoMaximo: el componente mide el contenedor (#tablero, ver estilos.css),
// asi las celdas se adaptan al ancho de la columna y los dos oceanos quedan lado a lado.
new BattleShipBoard(document.getElementById('tablero'), dispatcher, {
  tamanoFuente: 12,
  tamanoIcono: 18
});

view.handler('lugar', (lugar) => {
  const negrita = document.createElement('strong');
  negrita.textContent = lugar;
  document.getElementById('lugar').replaceChildren('Lugar del combate: ', negrita);
});

// Reemplaza la lista completa; el primero se marca como seleccionado (solo estilo)
view.handler('barcosPendientes', (lista) => {
  listaBarcos.replaceChildren();
  lista.forEach((barco, indice) => {
    const fila = document.createElement('tr');
    if (indice === 0) {
      fila.className = 'barco-seleccionado';
    }
    const numero = document.createElement('td');
    numero.textContent = indice + 1;
    const nombre = document.createElement('td');
    nombre.textContent = barco.name;
    fila.appendChild(numero);
    fila.appendChild(nombre);
    listaBarcos.appendChild(fila);
  });
});

view.handler('leyenda', (texto) => {
  document.getElementById('leyenda').textContent = texto;
});

view.handler('navegar', (url) => {
  window.location.href = url;
});

document.querySelectorAll('input[name="orientacion"]').forEach((radio) => {
  radio.addEventListener('change', () => {
    dispatcher.submit('/Deployment/cambiarOrientacion', { orientacion: radio.value });
  });
});

document.getElementById('btnLibrar').addEventListener('click', () => {
  dispatcher.submit('/Deployment/librarBatalla', {});
});

document.getElementById('btnVolver').addEventListener('click', () => {
  dispatcher.submit('/Deployment/volver', {});
});

dispatcher.startView(view);

new SSECommandDispatcher('/Deployment/registrarSSE', dispatcher,
  () => mostrarMensaje('Conexión cerrada'));
