import dispatcher from '/CommandDispatcher.js';

// Vista pasiva: muestra lo que manda el presentador y le pasa lo que escribe el usuario.
// No valida nada: los errores los informa el servidor (onException).

const selectTactica = document.getElementById('tactica');
const cuerpoFlota = document.getElementById('cuerpoFlota');

const view = dispatcher.registerView('crearBatalla', {
  urlInicio: '/NewBattle/vistaConectada',
  urlCierre: '/NewBattle/vistaCerrada',
  onError: (status, texto) => mostrarMensaje(`Error ${status}: ${texto}`),
  onException: (msg) => mostrarMensaje(msg)
});

// el valor de cada opción es su posición en la lista: es lo que espera el presentador
view.handler('tacticas', (lista) => {
  selectTactica.innerHTML = '';
  lista.forEach((tactica, indice) => {
    const opcion = document.createElement('option');
    opcion.value = indice;
    opcion.textContent = tactica.name;
    selectTactica.appendChild(opcion);
  });
});

// una fila por tipo, en el mismo orden en que llegan (las cantidades se mandan en ese orden)
view.handler('tiposDeBarco', (lista) => {
  cuerpoFlota.innerHTML = '';
  lista.forEach((tipo) => {
    const fila = document.createElement('tr');
    fila.appendChild(crearCelda(tipo.name));
    fila.appendChild(crearCelda(tipo.size));
    fila.appendChild(crearCeldaCantidad());
    cuerpoFlota.appendChild(fila);
  });
});

view.handler('navegar', (url) => {
  window.location.href = url;
});

function crearCelda(texto) {
  const celda = document.createElement('td');
  celda.textContent = texto;
  return celda;
}

function crearCeldaCantidad() {
  const celda = document.createElement('td');
  const input = document.createElement('input');
  input.type = 'number';
  input.className = 'campo campo-numero cantidad';
  input.value = 0;
  celda.appendChild(input);
  return celda;
}

function leerCantidades() {
  const cantidades = [];
  document.querySelectorAll('.cantidad').forEach((input) => {
    cantidades.push(input.value);
  });
  return cantidades;
}

document.getElementById('btnContinuar').addEventListener('click', () => {
  dispatcher.submit('/NewBattle/continuar', {
    lugar: document.getElementById('lugar').value,
    posTactica: selectTactica.value,
    filas: document.getElementById('filas').value,
    columnas: document.getElementById('columnas').value,
    cantidades: leerCantidades()
  });
});

document.getElementById('btnVolver').addEventListener('click', () => {
  dispatcher.submit('/NewBattle/volver', {});
});

dispatcher.startView(view);
