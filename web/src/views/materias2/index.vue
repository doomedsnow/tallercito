<template>
  <div style="padding: 16px">
    

    <div class="toolbar">
      <div class="filters">
        <el-input v-model="search" placeholder="Buscar por nombre de materia" clearable style="max-width: 360px" @keyup.enter="aplicarFiltros" />
        <el-radio-group v-model="estado" @change="aplicarFiltros">
          <el-radio-button label="activos">activos</el-radio-button>
          <el-radio-button label="bajas">bajas</el-radio-button>
          <el-radio-button label="Todos">Todos</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="aplicarFiltros">Buscar</el-button>
      </div>
      <div class="pager-center">
        <el-button size="small" @click="prevPage" :disabled="currentPage <= 1">Anterior</el-button>
        <template v-for="n in totalPages" :key="n">
          <el-button size="small" :type="currentPage === n ? 'primary' : 'default'" :plain="currentPage !== n" @click="onPageChange(n)">{{ n }}</el-button>
        </template>
        <el-button size="small" type="primary" @click="nextPage" :disabled="currentPage >= totalPages">Siguiente</el-button>
      </div>
      <div>
        <el-button type="success" @click="openCreateMateria">
          <el-icon style="margin-right:6px"><Plus /></el-icon>
          Nueva materia
        </el-button>
      </div>
    </div>

    <el-table :data="paginados" stripe style="width:100%">
      <el-table-column prop="nombre" label="Materia" min-width="240" />
      <el-table-column prop="codigo" label="Codigo" width="160" />
      <el-table-column label="Estado" width="180">
        <template #default="scope">
          <div style="display:flex;align-items:center;gap:8px;">
            <el-icon :style="{ color: scope.row.estado === 'activo' ? '#67C23A' : '#F56C6C' }">
              <CircleCheckFilled v-if="scope.row.estado === 'activo'" />
              <CircleCloseFilled v-else />
            </el-icon>
            <el-tag :type="scope.row.estado === 'activo' ? 'success' : 'danger'">
              {{ scope.row.estado === 'activo' ? 'activo' : 'baja' }}
            </el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="Paralelos" width="140" align="center">
        <template #default="scope">
          <el-button size="small" @click="openParalelosDlg(scope.row)">Paralelos</el-button>
        </template>
      </el-table-column>
      <el-table-column label="Items" width="120" align="center">
        <template #default="scope">
          <el-button size="small" @click="verItems(scope.row)">Items</el-button>
        </template>
      </el-table-column>
      <el-table-column label="Modificar" width="110" align="center">
        <template #default="scope">
          <el-tooltip content="Modificar materia" placement="top">
            <el-button type="primary" link @click="onModificarMateria(scope.row)">
              <el-icon><Edit /></el-icon>
            </el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="Habilitar" width="110" align="center">
        <template #default="scope">
          <template v-if="scope.row.estado==='baja'">
            <el-button type="success" link @click="openEnableMateria(scope.row)">
              <el-icon><SwitchButton /></el-icon>
            </el-button>
          </template>
          <template v-else>
            <el-tooltip content="Ya activo" placement="top">
              <span style="opacity:.35;">
                <el-icon><SwitchButton /></el-icon>
              </span>
            </el-tooltip>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="Eliminar" width="110" align="center">
        <template #default="scope">
          <el-button type="danger" link :disabled="scope.row.estado==='baja'" @click="openDeleteMateria(scope.row)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Paginación inferior centrada -->
    <div style="display:flex;justify-content:center;margin-top:12px;">
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="filtrados.length"
        @current-change="onPageChange"
      />
    </div>

    <!-- Dialogo: Paralelos de la materia -->
    <el-dialog v-model="paralelosDlgVisible" :title="'Paralelos de ' + (dlgMateriaParalelos ? dlgMateriaParalelos.nombre : '')" width="720px" :close-on-click-modal="false">
      <div style="display:flex;justify-content:flex-end;margin-bottom:8px;">
        <el-button type="success" size="small" @click="openCreateParalelo">Agregar paralelo</el-button>
      </div>
      <el-table :data="dlgParalelos" size="small" stripe>
        <el-table-column prop="nombre" label="Paralelo" min-width="220" />
        <el-table-column prop="gestion" label="Gestion" width="120" align="center" />
        <el-table-column label="Estado" width="160" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.estado === 'activo' ? 'success' : 'danger'">{{ scope.row.estado }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Eliminar" width="120" align="center">
          <template #default="scope">
            <el-popconfirm title="Confirmar eliminacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="deleteParalelo(scope.row)">
              <template #reference>
                <el-button size="small" type="danger">Eliminar</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- Dialogo: Nuevo paralelo para la materia -->
    <el-dialog v-model="createPVisible" title="Nuevo paralelo" width="420px" :close-on-click-modal="false">
      <el-form label-width="120px">
        <el-form-item label="Paralelo">
          <el-select v-model="selectedParaleloId" placeholder="Seleccione paralelo" style="width:100%">
            <el-option v-for="p in paralelosAll" :key="p.id" :label="p.nombre" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="createPVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar guardado?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveCreateParalelo">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <!-- Dialogo: Editar paralelo -->
    <el-dialog v-model="editPVisible" title="Editar paralelo" width="420px" :close-on-click-modal="false">
      <el-form :model="editPForm" label-width="120px">
        <el-form-item label="Nombre">
          <el-input v-model="editPForm.nombre" />
        </el-form-item>
        <el-form-item label="Estado">
          <el-radio-group v-model="editPForm.estado">
            <el-radio-button label="activo">activo</el-radio-button>
            <el-radio-button label="baja">baja</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="editPVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar modificacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveEditParalelo">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <!-- Dialogo: Nueva materia -->
    <el-dialog v-model="createMVisible" title="Nueva materia" width="500px" :close-on-click-modal="false">
      <el-form :model="createMForm" label-width="140px">
        <el-form-item label="Sigla">
          <el-input v-model="createMForm.codigo" placeholder="Ej: MAT-101" />
        </el-form-item>
        <el-form-item label="Nombre de materia">
          <el-input v-model="createMForm.nombre" />
        </el-form-item>
        <el-form-item label="Nivel">
          <el-select v-model="createMForm.nivel" placeholder="Seleccione nivel" style="width:100%">
            <el-option v-for="n in niveles" :key="n.value" :label="n.label" :value="n.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="createMVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar guardado?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveCreateMateria">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <!-- Dialogo: Editar materia -->
    <el-dialog v-model="editMVisible" title="Editar materia" width="500px" :close-on-click-modal="false">
      <el-form :model="editMForm" label-width="140px">
        <el-form-item label="Sigla">
          <el-input v-model="editMForm.codigo" placeholder="Ej: MAT-101" />
        </el-form-item>
        <el-form-item label="Nombre de materia">
          <el-input v-model="editMForm.nombre" />
        </el-form-item>
        <el-form-item label="Nivel">
          <el-select v-model="editMForm.nivel" placeholder="Seleccione nivel" style="width:100%">
            <el-option v-for="n in niveles" :key="n.value" :label="n.label" :value="n.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="editMVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar modificacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveEditMateria">
            <template #reference>
              <el-button type="primary">Modificar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <!-- Dialogo: Eliminar materia -->
    <el-dialog v-model="deleteMVisible" title="Eliminar materia" width="420px" :close-on-click-modal="false">
      <div>
        <p>Seguro de eliminar la materia <strong>{{ deleteMRow ? deleteMRow.nombre : '' }}</strong>?</p>
      </div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelDeleteMateria">Cancelar</el-button>
          <el-button type="danger" @click="confirmDeleteMateria">Aceptar</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Dialogo: Habilitar materia -->
    <el-dialog v-model="enableMVisible" title="Habilitar materia" width="420px" :close-on-click-modal="false">
      <div>
        <p>Seguro de habilitar la materia <strong>{{ enableMRow ? enableMRow.nombre : '' }}</strong>?</p>
      </div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelEnableMateria">Cancelar</el-button>
          <el-button type="primary" @click="confirmEnableMateria">Aceptar</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Dialogos de Items -->
    <el-dialog v-model="createIVisible" title="Nuevo item" width="420px" :close-on-click-modal="false">
      <el-form :model="createIForm" label-width="120px">
        <el-form-item label="Nombre">
          <el-input v-model="createIForm.nombre" />
        </el-form-item>
        <el-form-item label="Estado">
          <el-radio-group v-model="createIForm.estado">
            <el-radio-button label="activo">activo</el-radio-button>
            <el-radio-button label="baja">baja</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="createIVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar guardado?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveCreateItem">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="editIVisible" title="Editar item" width="420px" :close-on-click-modal="false">
      <el-form :model="editIForm" label-width="120px">
        <el-form-item label="Nombre">
          <el-input v-model="editIForm.nombre" />
        </el-form-item>
        <el-form-item label="Estado">
          <el-radio-group v-model="editIForm.estado">
            <el-radio-button label="activo">activo</el-radio-button>
            <el-radio-button label="baja">baja</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="editIVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar modificacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveEditItem">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>
  </div>
  
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { CircleCheckFilled, CircleCloseFilled, Edit, Delete, SwitchButton, Plus } from '@element-plus/icons-vue'

// Filtros
const search = ref('')
const estado = ref('Todos')

// Datos de ejemplo (en memoria)
const materias = reactive([
  { id: 1, nombre: 'Matematica I', codigo: 'MAT-101', nivel: '1', estado: 'activo' },
  { id: 2, nombre: 'Fisica I', codigo: 'FIS-101', nivel: '1', estado: 'baja' },
  { id: 3, nombre: 'Programacion', codigo: 'INF-110', nivel: '2', estado: 'activo' },
  { id: 4, nombre: 'Quimica', codigo: 'QUI-102', nivel: '2', estado: 'baja' },
])

const criterio = reactive({ nombre: '', estado: 'Todos' })
const aplicarFiltros = () => { criterio.nombre = (search.value || '').trim(); criterio.estado = estado.value; currentPage.value = 1 }

const filtrados = computed(() => {
  const texto = (criterio.nombre || '').toLowerCase()
  const est = criterio.estado
  return materias.filter(m => {
    const byName = !texto || m.nombre.toLowerCase().includes(texto)
    const byEstado = est === 'Todos' || (est === 'activos' && m.estado === 'activo') || (est === 'bajas' && m.estado === 'baja')
    return byName && byEstado
  })
})

// Paginacion
const currentPage = ref(1)
const pageSize = 10
const paginados = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filtrados.value.slice(start, start + pageSize)
})
const onPageChange = (page) => { currentPage.value = page }
const totalPages = computed(() => Math.max(1, Math.ceil(filtrados.value.length / pageSize)))
const nextPage = () => { if (currentPage.value < totalPages.value) currentPage.value += 1 }
const prevPage = () => { if (currentPage.value > 1) currentPage.value -= 1 }

// Gestion de paralelos por materia (en memoria)
const selectedMateria = ref(null)
const materiaParalelos = reactive({})
const selectedParalelos = computed(() => selectedMateria.value ? (materiaParalelos[selectedMateria.value.id] || []) : [])

const ensureParalelos = (materia) => {
  const id = materia.id
  if (!materiaParalelos[id]) {
    materiaParalelos[id] = [
      { id: 1, nombre: 'Paralelo 1', gestion: 2025, estado: 'activo' },
      { id: 2, nombre: 'Paralelo 2', gestion: 2025, estado: 'baja' },
    ]
  }
}

const paralelosDlgVisible = ref(false)
const dlgMateriaParalelos = ref(null)
const openParalelosDlg = (row) => { dlgMateriaParalelos.value = row; ensureParalelos(row); selectedMateria.value = row; paralelosDlgVisible.value = true }
const dlgParalelos = computed(() => dlgMateriaParalelos.value ? (materiaParalelos[dlgMateriaParalelos.value.id] || []) : [])
const deleteParalelo = (row) => {
  const materiaId = dlgMateriaParalelos.value ? dlgMateriaParalelos.value.id : (selectedMateria.value && selectedMateria.value.id)
  if (!materiaId) return
  const list = materiaParalelos[materiaId]
  if (!list) return
  const idx = list.findIndex(p=>p.id===row.id)
  if (idx!==-1) list.splice(idx,1)
}

// Crear materia (en memoria)
const createMVisible = ref(false)
const niveles = [
  { value: '1', label: 'Nivel 1' },
  { value: '2', label: 'Nivel 2' },
  { value: '3', label: 'Nivel 3' },
]
const createMForm = reactive({ nombre: '', codigo: '', nivel: '', estado: 'activo' })

// Catálogo de paralelos (para asignar luego desde el diálogo de Paralelos)
const paralelosCatalog = ref([
  { id: 101, nombre: 'Paralelo A' },
  { id: 102, nombre: 'Paralelo B' },
  { id: 103, nombre: 'Paralelo C' },
])
const openCreateMateria = () => { createMForm.nombre=''; createMForm.codigo=''; createMForm.nivel=''; createMVisible.value = true }
const saveCreateMateria = () => {
  const nombre = (createMForm.nombre || '').trim()
  const codigo = (createMForm.codigo || '').trim()
  const nivel = (createMForm.nivel || '').trim()
  if (!nombre || !codigo || !nivel) return
  const nextId = materias.reduce((m, it) => Math.max(m, it.id || 0), 0) + 1
  materias.unshift({ id: nextId, nombre, codigo, nivel, estado: 'activo' })
  createMVisible.value = false
  aplicarFiltros()
}

// Editar / eliminar / habilitar materia
const editMVisible = ref(false)
const editMForm = reactive({ id: null, nombre: '', codigo: '', nivel: '' })
const onModificarMateria = (row) => { editMForm.id=row.id; editMForm.nombre=row.nombre; editMForm.codigo=row.codigo; editMForm.nivel=row.nivel || ''; editMVisible.value = true }
const saveEditMateria = () => {
  const idx = materias.findIndex(m=>m.id===editMForm.id)
  if (idx!==-1){
    const nombre = (editMForm.nombre||'').trim()
    const codigo = (editMForm.codigo||'').trim()
    const nivel = (editMForm.nivel||'').trim()
    if (!nombre || !codigo || !nivel) return
    materias[idx].nombre = nombre
    materias[idx].codigo = codigo
    materias[idx].nivel = nivel
  }
  editMVisible.value = false
  aplicarFiltros()
}
const onEliminarMateria = (row) => { const idx = materias.findIndex(m => m.id === row.id); if (idx !== -1) { materias[idx].estado = 'baja' } aplicarFiltros() }
const onHabilitarMateria = (row) => { const idx = materias.findIndex(m => m.id === row.id); if (idx !== -1) { materias[idx].estado = 'activo' } aplicarFiltros() }

// Eliminar (baja lógica) con dialogo de confirmación
const deleteMVisible = ref(false)
const deleteMRow = ref(null)
const openDeleteMateria = (row) => { deleteMRow.value = row; deleteMVisible.value = true }
const cancelDeleteMateria = () => { deleteMVisible.value = false; deleteMRow.value = null }
const confirmDeleteMateria = () => {
  if (deleteMRow.value) {
    const idx = materias.findIndex(m => m.id === deleteMRow.value.id)
    if (idx !== -1) { materias[idx].estado = 'baja' }
  }
  deleteMVisible.value = false
  deleteMRow.value = null
  aplicarFiltros()
}

// Crear / Editar paralelo asignado
const createPVisible = ref(false)
const paralelosAll = ref([])
const selectedParaleloId = ref(null)
// Habilitar con dialogo de confirmacion
const enableMVisible = ref(false)
const enableMRow = ref(null)
const openEnableMateria = (row) => { enableMRow.value = row; enableMVisible.value = true }
const cancelEnableMateria = () => { enableMVisible.value = false; enableMRow.value = null }
const confirmEnableMateria = () => {
  if (enableMRow.value) {
    const idx = materias.findIndex(m => m.id === enableMRow.value.id)
    if (idx !== -1) { materias[idx].estado = 'activo' }
  }
  enableMVisible.value = false
  enableMRow.value = null
  aplicarFiltros()
}
paralelosAll.value = [...paralelosCatalog.value]
const openCreateParalelo = () => { selectedParaleloId.value=null; createPVisible.value = true }
const saveCreateParalelo = () => {
  if (!selectedMateria.value) return
  ensureParalelos(selectedMateria.value)
  const list = materiaParalelos[selectedMateria.value.id]
  const p = paralelosAll.value ? paralelosAll.value.find(pp=>pp.id===selectedParaleloId.value) : null
  if (!p) return
  const gestionPredeterminada = new Date().getFullYear()
  const exists = list.some(pp=>pp.id===p.id && pp.gestion===gestionPredeterminada)
  if (exists) { createPVisible.value=false; return }
  list.unshift({ id: p.id, nombre: p.nombre, gestion: gestionPredeterminada, estado: 'activo' })
  createPVisible.value = false
}

const editPVisible = ref(false)
const editPForm = reactive({ id: null, nombre: '', estado: 'activo' })
const editParalelo = (row) => { editPForm.id=row.id; editPForm.nombre=row.nombre; editPForm.estado=row.estado; editPVisible.value = true }
const saveEditParalelo = () => {
  if (!selectedMateria.value) return
  const list = materiaParalelos[selectedMateria.value.id]
  const idx = list.findIndex(p=>p.id===editPForm.id)
  if (idx!==-1) { list[idx].nombre = (editPForm.nombre||'').trim(); list[idx].estado = editPForm.estado }
  editPVisible.value = false
}

// Gestion de items por materia (simple)
const selectedMateriaItems = ref(null)
const itemsPorMateria = reactive({})
const selectedItems = computed(() => selectedMateriaItems.value ? (itemsPorMateria[selectedMateriaItems.value.id] || []) : [])
const ensureItems = (materia) => {
  const id = materia.id
  if (!itemsPorMateria[id]) {
    itemsPorMateria[id] = [
      { id: 1, nombre: 'Item 1', estado: 'activo' },
      { id: 2, nombre: 'Item 2', estado: 'baja' },
    ]
  }
}
const verItems = (row) => { selectedMateriaItems.value = row; ensureItems(row) }

const createIVisible = ref(false)
const createIForm = reactive({ nombre: '', estado: 'activo' })
const openCreateItem = () => { createIForm.nombre=''; createIForm.estado='activo'; createIVisible.value = true }
const saveCreateItem = () => {
  if (!selectedMateriaItems.value) return
  const list = itemsPorMateria[selectedMateriaItems.value.id]
  const nombre = (createIForm.nombre || '').trim()
  if (!nombre) return
  const nextId = list.reduce((m,p)=>Math.max(m,p.id),0)+1
  list.unshift({ id: nextId, nombre, estado: createIForm.estado })
  createIVisible.value = false
}

const editIVisible = ref(false)
const editIForm = reactive({ id: null, nombre: '', estado: 'activo' })
const editItem = (row) => { editIForm.id=row.id; editIForm.nombre=row.nombre; editIForm.estado=row.estado; editIVisible.value = true }
const saveEditItem = () => {
  if (!selectedMateriaItems.value) return
  const list = itemsPorMateria[selectedMateriaItems.value.id]
  const idx = list.findIndex(p=>p.id===editIForm.id)
  if (idx!==-1) { list[idx].nombre = (editIForm.nombre||'').trim(); list[idx].estado = editIForm.estado }
  editIVisible.value = false
}

aplicarFiltros()
</script>

<style scoped>
.toolbar { display:flex; gap:12px; align-items:center; margin:12px 0 20px; flex-wrap:wrap; justify-content: space-between; }
.filters { display:flex; gap:12px; align-items:center; flex-wrap:wrap; }
h2 { margin: 0 0 12px 0; }
.pager-center { display: inline-flex; gap: 6px; align-items: center; }
</style>
