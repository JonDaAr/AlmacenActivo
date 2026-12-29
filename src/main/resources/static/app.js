"use strict";
const $ = selector => document.querySelector(selector);
const dialogo = $("#dialogo");
const editor = $("#editor");
const filtros = $("#filtros");
const estado = {page: 0, size: 10, filtros: {}, pagina: null, solicitud: 0, guardar: null};
const moneda = new Intl.NumberFormat("es-AR", {style: "currency", currency: "ARS"});

function aviso(texto, fallo = false) {
  $("#aviso").textContent = texto;
  $("#aviso").classList.toggle("fallo", fallo);
}

async function api(ruta, opciones = {}) {
  const respuesta = await fetch(ruta, {
    ...opciones,
    headers: {"Content-Type": "application/json", ...(opciones.headers || {})}
  });
  if (respuesta.status === 204) return null;
  const cuerpo = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    const campos = Object.entries(cuerpo?.fieldErrors || {})
      .map(([campo, mensajes]) => campo + ": " + mensajes.join(", ")).join("\n");
    throw new Error([cuerpo?.message || "No se pudo completar la solicitud.", campos].filter(Boolean).join("\n"));
  }
  return cuerpo;
}

function elemento(tag, texto, clase) {
  const nodo = document.createElement(tag);
  if (texto !== undefined) nodo.textContent = texto;
  if (clase) nodo.className = clase;
  return nodo;
}

function boton(texto, accion, deshabilitado = false) {
  const b = elemento("button", texto, "secundario");
  b.type = "button";
  b.disabled = deshabilitado;
  b.addEventListener("click", accion);
  return b;
}

function mostrar(pagina) {
  const filas = $("#filas");
  filas.replaceChildren();
  for (const p of pagina.content) {
    const fila = elemento("tr");
    const nombre = elemento("td", p.nombre);
    nombre.append(elemento("small", p.categoria));
    const precio = elemento("td", moneda.format(p.precio));
    const stock = elemento("td", String(p.stockActual));
    const promo = elemento("td");
    const activa = p.promocion?.activa === true;
    promo.append(elemento("span", activa ? "Activa" : "Sin activa", "insignia" + (activa ? " activa" : "")));
    if (activa) promo.append(elemento("small", moneda.format(p.promocion.precioPromocional)));
    const acciones = elemento("td");
    const grupo = elemento("div", undefined, "acciones");
    grupo.append(boton("Editar", () => abrirProducto(p)),
      boton("Promoción", () => abrirPromocion(p)),
      boton("Vender", () => abrirVenta(p), !activa || p.stockActual < 1));
    acciones.append(grupo);
    fila.append(nombre, precio, stock, promo, acciones);
    filas.append(fila);
  }
  if (!pagina.content.length) {
    const celda = elemento("td", "No hay productos para estos filtros.");
    celda.colSpan = 5;
    const fila = elemento("tr");
    fila.append(celda);
    filas.append(fila);
  }
  $("#resumen").textContent = pagina.totalElements + " productos";
  $("#pagina").textContent = pagina.totalPages ? `Página ${pagina.page + 1} de ${pagina.totalPages}` : "Sin páginas";
  $("#anterior").disabled = pagina.page === 0;
  $("#siguiente").disabled = pagina.page + 1 >= pagina.totalPages;
}

async function cargar() {
  const numero = ++estado.solicitud;
  const parametros = new URLSearchParams({page: estado.page, size: estado.size, ...estado.filtros});
  try {
    const pagina = await api("/api/productos?" + parametros);
    if (numero !== estado.solicitud) return;
    if (pagina.totalPages > 0 && estado.page >= pagina.totalPages) {
      estado.page = pagina.totalPages - 1;
      return cargar();
    }
    estado.pagina = pagina;
    mostrar(pagina);
  } catch (e) {
    if (numero === estado.solicitud) aviso(e.message, true);
  }
}

function campo(nombre, etiqueta, tipo, valor, opciones = {}) {
  const label = elemento("label", etiqueta);
  const input = document.createElement(tipo === "select" ? "select" : "input");
  input.name = nombre;
  if (tipo === "select") {
    for (const [v, t] of [["true", "Activa"], ["false", "Inactiva"]]) {
      const opcion = elemento("option", t);
      opcion.value = v;
      input.append(opcion);
    }
  } else {
    input.type = tipo;
    input.required = true;
  }
  if (valor !== undefined && valor !== null) input.value = String(valor);
  Object.assign(input, opciones);
  label.append(input);
  $("#campos").append(label);
}

function preparar(titulo, textoBoton, guardar) {
  $("#titulo-dialogo").textContent = titulo;
  $("#guardar").textContent = textoBoton;
  $("#campos").replaceChildren();
  $("#error").textContent = "";
  estado.guardar = guardar;
}

function abrirProducto(p = null) {
  preparar(p ? "Editar producto" : "Nuevo producto", "Guardar", async datos => {
    const cuerpo = {nombre: datos.get("nombre"), categoria: datos.get("categoria"),
      precio: Number(datos.get("precio")), stockActual: Number(datos.get("stockActual"))};
    if (p) cuerpo.version = p.version;
    await api(p ? "/api/productos/" + p.id : "/api/productos", {
      method: p ? "PUT" : "POST", body: JSON.stringify(cuerpo)
    });
  });
  campo("nombre", "Nombre", "text", p?.nombre, {maxLength: 120});
  campo("categoria", "Categoría", "text", p?.categoria, {maxLength: 80});
  campo("precio", "Precio normal (ARS)", "number", p?.precio, {min: "0.01", step: "0.01"});
  campo("stockActual", "Stock actual", "number", p?.stockActual ?? 0, {min: "0", step: "1"});
  dialogo.showModal();
}

function abrirPromocion(p) {
  preparar("Promoción · " + p.nombre, "Guardar", async datos => {
    await api("/api/productos/" + p.id + "/promocion", {method: "PUT", body: JSON.stringify({
      precioPromocional: Number(datos.get("precioPromocional")),
      activa: datos.get("activa") === "true", version: p.version
    })});
  });
  campo("precioPromocional", "Precio promocional (ARS)", "number", p.promocion?.precioPromocional,
    {min: "0.01", step: "0.01"});
  campo("activa", "Estado", "select", p.promocion?.activa ?? true);
  dialogo.showModal();
}

function abrirVenta(p) {
  preparar("Venta · " + p.nombre, "Confirmar venta", async datos => {
    const orden = await api("/api/productos/" + p.id + "/ventas", {method: "POST", body: JSON.stringify({
      cantidad: Number(datos.get("cantidad")), version: p.version
    })});
    return "Venta #" + orden.id + " registrada.";
  });
  campo("cantidad", "Cantidad disponible: " + p.stockActual, "number", 1,
    {min: "1", max: String(p.stockActual), step: "1"});
  dialogo.showModal();
}

editor.addEventListener("submit", async evento => {
  evento.preventDefault();
  const guardar = $("#guardar");
  guardar.disabled = true;
  $("#error").textContent = "";
  try {
    const mensaje = await estado.guardar(new FormData(editor));
    aviso(mensaje || "Cambios guardados.");
    dialogo.close();
    await cargar();
  } catch (e) {
    $("#error").textContent = e.message;
    aviso("");
  } finally {
    guardar.disabled = false;
  }
});

filtros.addEventListener("submit", evento => {
  evento.preventDefault();
  estado.filtros = Object.fromEntries([...new FormData(filtros)].filter(([, v]) => v.trim() !== ""));
  estado.page = 0;
  aviso("");
  cargar();
});
$("#nuevo").addEventListener("click", () => abrirProducto());
$("#cancelar").addEventListener("click", () => dialogo.close());
$("#anterior").addEventListener("click", () => { if (estado.page > 0) { estado.page--; cargar(); } });
$("#siguiente").addEventListener("click", () => {
  if (estado.pagina && estado.page + 1 < estado.pagina.totalPages) { estado.page++; cargar(); }
});
cargar();
