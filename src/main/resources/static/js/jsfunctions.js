//let currentAction = null;
//let deleteId = null;
//let modalForm = new bootstrap.Modal(document.getElementById('modalForm'));
//let modalDelete = new bootstrap.Modal(document.getElementById('modalDelete'));

function showToast(message, type="success") {
    const toastEl = document.getElementById("alert-toast");
    const toastBody = toastEl.querySelector(".toast-body");

    toastEl.className = `toast align-items-center text-bg-${type} border-0`;
    toastBody.innerText = message;

    const toast = new bootstrap.Toast(toastEl, { delay: 5000 });
    toast.show();
}



//async function cargarLineas() {
//    const res = await fetch('/api/linea/nombre');
//	if(!res.ok){
//		console.error("Error al cargar lineas", res.status);
//		return;
//	}
//    const lineas = await res.json();
//    const tbody = document.getElementById('lineas-table-body');
//    tbody.innerHTML = '';
//
//    lineas.forEach(p => {
//        const row = document.createElement('tr');
//        row.innerHTML = `
//            <td>${p.id}</td>
//            <td>${p.nombre}</td>
//            <td>${p.nave.nombre}</td>
//            <td>${p.parada.nombre}</td>
//            <td>
//                <button class="btn btn-sm btn-outline-primary me-2" onclick="openEditModal(${p.id}, '${p.nombre}', ${p.nave.id}, ${p.parada.id})">
//                    <i class="fa fa-pencil"></i>
//                </button>
//                <button class="btn btn-sm btn-outline-danger" onclick="openDeleteModal(${p.id}, '${p.nombre}')">
//                    <i class="fa fa-trash"></i>
//                </button>
//            </td>
//        `;
//        tbody.appendChild(row);
//    });
//}
//
//async function cargarOpcionesSelect(url, selectId) {
//    const res = await fetch(url);
//    const datos = await res.json();
//    const select = document.getElementById(selectId);
//    select.innerHTML = '';
//    datos.forEach((item, index) => {
//        const option = document.createElement('option');
//        option.value = item.id;
//        option.textContent = item.nombre;
//        if (index === 0) option.selected = true;
//        select.appendChild(option);
//    });
//}
//
//async function openCreateModal() {
//    document.getElementById('modal-title').innerText = "Crear nueva línea";
//    document.getElementById('linea-id').value = "";
//    document.getElementById('linea-nombre').value = "";
//
//    await cargarOpcionesSelect('/api/nave', 'linea-nave');
//    await cargarOpcionesSelect('/api/parada', 'linea-parada');
//
//    currentAction = "create";
//    modalForm.show();
//}
//
//async function openEditModal(id, nombre, naveId, paradaId) {
//    document.getElementById('modal-title').innerText = "Editar línea";
//    document.getElementById('linea-id').value = id;
//    document.getElementById('linea-nombre').value = nombre;
//
//    await cargarOpcionesSelect('/api/nave', 'linea-nave');
//    await cargarOpcionesSelect('/api/parada', 'linea-parada');
//
//    document.getElementById('linea-nave').value = naveId;
//    document.getElementById('linea-parada').value = paradaId;
//
//    currentAction = "edit";
//    modalForm.show();
//}
//
//async function saveLinea() {
//    const id = document.getElementById('linea-id').value;
//    const nombre = document.getElementById('linea-nombre').value.trim();
//    const naveId = document.getElementById('linea-nave').value;
//    const paradaId = document.getElementById('linea-parada').value;
//
//    if (!nombre || !naveId || !paradaId) {
//        alert("Debe completar todos los campos");
//        return;
//    }
//
//    let url = '/api/linea';
//    let method = 'POST';
//    let body = { nombre, nave: { id: naveId }, parada: { id: paradaId } };
//
//    if (currentAction === "edit") {
//        method = 'PUT';
//        body.id = id;
//    }
//
//    await fetch(url, {
//        method,
//        headers: { 'Content-Type': 'application/json' },
//        body: JSON.stringify(body)
//    });
//
//    modalForm.hide();
//    cargarLineas();
//}
//
//function openDeleteModal(id, nombre) {
//    document.getElementById('delete-message').innerText = `¿Desea eliminar la línea "${nombre}"?`;
//    deleteId = id;
//    modalDelete.show();
//}
//
//async function confirmDelete() {
//    await fetch(`/api/linea/${deleteId}`, { method: 'DELETE' });
//    modalDelete.hide();
//    cargarLineas();
//}
//
//cargarLineas();
