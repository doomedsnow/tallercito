<template>
  <div style="padding:16px">
    <div class="toolbar">
      <div class="filters">
        <el-input v-model="search" placeholder="Buscar por profesor o materia" clearable style="max-width: 360px" @keyup.enter="aplicarFiltros" />
        <el-select v-model="filtroNivel" placeholder="Nivel (Todos)" style="width: 160px" @change="aplicarFiltros">
          <el-option label="Todos" value="" />
          <el-option v-for="n in niveles" :key="n.value" :label="n.label" :value="n.value" />
        </el-select>
        <el-radio-group v-model="filtroEstado" @change="aplicarFiltros">
          <el-radio-button label="activos">Activos</el-radio-button>
          <el-radio-button label="bajas">Bajas</el-radio-button>
          <el-radio-button label="Todos">Todos</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="aplicarFiltros">Buscar</el-button>
      </div>
      <div>
        <el-button type="success" @click="openCreate">
          <el-icon style="margin-right:6px"><Plus /></el-icon>
          Nueva asignacion
        </el-button>
      </div>
    </div>

    <el-table :data="paginados" stripe style="width:100%">
      <el-table-column prop="nivel" label="Nivel" width="120" />
      <el-table-column prop="materia" label="Materia" min-width="200" />
      <el-table-column prop="profesor" label="Profesor" min-width="200" />
      <el-table-column prop="paralelo" label="Paralelo" width="140" />
      <el-table-column label="Estado" width="160">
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
      <el-table-column label="Modificar" width="120" align="center">
        <template #default="scope">
          <el-tooltip content="Modificar asignacion" placement="top">
            <el-button type="primary" link @click="openEdit(scope.row)">
              <el-icon><Edit /></el-icon>
            </el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="Eliminar" width="120" align="center">
        <template #default="scope">
          <el-tooltip :content="scope.row.estado==='baja' ? 'Ya esta en baja' : 'Eliminar asignacion'" placement="top">
            <span :style="scope.row.estado==='baja' ? 'opacity:.4' : ''">
              <el-button type="danger" link :disabled="scope.row.estado==='baja'" @click="openDelete(scope.row)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </span>
          </el-tooltip>
        </template>
      </el-table-column>
    </el-table>

    <div style="display:flex;justify-content:center;margin-top:12px;">
      <el-pagination background layout="prev, pager, next" :current-page="currentPage" :page-size="pageSize" :total="filtrados.length" @current-change="onPageChange" />
    </div>

    <!-- Crear asignacion -->
    <el-dialog v-model="createVisible" title="Nueva asignacion" width="520px" :close-on-click-modal="false">
      <el-form :model="createForm" label-width="200px">
        <el-form-item label="Nivel - Materia - Paralelo">
          <el-select v-model="createForm.nmpId" placeholder="Seleccione nivel - materia - paralelo" style="width:100%">
            <el-option v-for="op in nivelMateriaParaleloOptions" :key="op.id" :label="op.label" :value="op.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Profesor">
          <el-select v-model="createForm.profesorId" placeholder="Seleccione profesor" style="width:100%">
            <el-option v-for="p in profesoresCatalog" :key="p.id" :label="p.nombre" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="createVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar guardado?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveCreate">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <!-- Editar asignacion -->
    <el-dialog v-model="editVisible" title="Editar asignacion" width="520px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="200px">
        <el-form-item label="Nivel - Materia - Paralelo">
          <el-select v-model="editForm.nmpId" placeholder="Seleccione nivel - materia - paralelo" style="width:100%">
            <el-option v-for="op in nivelMateriaParaleloOptions" :key="op.id" :label="op.label" :value="op.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Profesor">
          <el-select v-model="editForm.profesorId" placeholder="Seleccione profesor" style="width:100%">
            <el-option v-for="p in profesoresCatalog" :key="p.id" :label="p.nombre" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="editVisible=false">Cancelar</el-button>
          <el-popconfirm title="Confirmar modificacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveEdit">
            <template #reference>
              <el-button type="primary">Modificar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <!-- Eliminar asignacion -->
    <el-dialog v-model="deleteVisible" title="Eliminar asignacion" width="420px" :close-on-click-modal="false">
      <div>
        <p>Seguro de eliminar la asignacion <strong>{{ deleteRow ? (deleteRow.profesor + ' - ' + deleteRow.materia) : '' }}</strong>?</p>
      </div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelDelete">Cancelar</el-button>
          <el-button type="danger" @click="confirmDelete">Aceptar</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { Plus, Edit, Delete, CircleCheckFilled, CircleCloseFilled, SwitchButton } from '@element-plus/icons-vue'

const search = ref('')
const filtroNivel = ref('')
const filtroEstado = ref('Todos')
const niveles = [ { value: '1', label: 'Nivel 1' }, { value: '2', label: 'Nivel 2' }, { value: '3', label: 'Nivel 3' } ]

const data = reactive([
  { id: 1, profesor: 'Juan Perez', materia: 'Matematica I', nivel: '1', paralelo: 'A', estado: 'activo' },
  { id: 2, profesor: 'Maria Lopez', materia: 'Fisica I', nivel: '1', paralelo: 'B', estado: 'baja' },
  { id: 3, profesor: 'Carlos Ruiz', materia: 'Programacion', nivel: '2', paralelo: 'C', estado: 'activo' },
])

const criterio = reactive({ q: '', nivel: '', estado: 'Todos' })
const aplicarFiltros = () => { criterio.q = (search.value || '').trim(); criterio.nivel = filtroNivel.value || ''; criterio.estado = filtroEstado.value; currentPage.value = 1 }

const filtrados = computed(() => {
  const q = (criterio.q || '').toLowerCase()
  const nv = (criterio.nivel || '')
  const est = criterio.estado
  return data.filter(r => {
    const matchTexto = !q || r.profesor.toLowerCase().includes(q) || r.materia.toLowerCase().includes(q)
    const matchNivel = !nv || r.nivel === nv
    const matchEstado = est === 'Todos' || (est === 'activos' && r.estado === 'activo') || (est === 'bajas' && r.estado === 'baja')
    return matchTexto && matchNivel && matchEstado
  })
})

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

// Catálogos para selects
const profesoresCatalog = ref([
  { id: 1, nombre: 'Juan Perez' },
  { id: 2, nombre: 'Maria Lopez' },
  { id: 3, nombre: 'Carlos Ruiz' },
])
const materiasCatalog = ref([
  { id: 'MAT-101', nombre: 'Matematica I', niveles: ['1'], paralelos: ['A','B'] },
  { id: 'FIS-101', nombre: 'Fisica I', niveles: ['1'], paralelos: ['A','B'] },
  { id: 'INF-110', nombre: 'Programacion', niveles: ['2'], paralelos: ['C'] },
])
const nivelMateriaParaleloOptions = computed(() => {
  return materiasCatalog.value.flatMap(mat => mat.niveles.flatMap(nv => (mat.paralelos && mat.paralelos.length ? mat.paralelos : ['A']).map(par => ({
    id: `${nv}|${mat.id}|${par}`,
    nivel: nv,
    materia: mat.nombre,
    paralelo: par,
    label: `Nivel ${nv} - ${mat.nombre} - ${par}`
  }))))
})

const createVisible = ref(false)
const createForm = reactive({ nmpId: null, profesorId: null })
const openCreate = () => { createForm.nmpId=null; createForm.profesorId=null; createVisible.value = true }
const saveCreate = () => {
  const sel = nivelMateriaParaleloOptions.value.find(o => o.id === createForm.nmpId)
  const prof = profesoresCatalog.value.find(p => p.id === createForm.profesorId)
  if (!sel || !prof) return
  const nextId = data.reduce((m, it) => Math.max(m, it.id || 0), 0) + 1
  data.unshift({ id: nextId, profesor: prof.nombre, materia: sel.materia, nivel: sel.nivel, paralelo: sel.paralelo, estado: 'activo' })
  createVisible.value = false
  aplicarFiltros()
}

const editVisible = ref(false)
const editForm = reactive({ id: null, nmpId: null, profesorId: null })
const openEdit = (row) => {
  editForm.id = row.id
  const found = nivelMateriaParaleloOptions.value.find(o => o.nivel === row.nivel && o.materia === row.materia && o.paralelo === row.paralelo)
  editForm.nmpId = found ? found.id : null
  let prof = profesoresCatalog.value.find(p => p.nombre === row.profesor)
  if (!prof) {
    const nextProfId = profesoresCatalog.value.reduce((m, p) => Math.max(m, p.id || 0), 0) + 1
    prof = { id: nextProfId, nombre: row.profesor }
    profesoresCatalog.value.push(prof)
  }
  editForm.profesorId = prof.id
  editVisible.value = true
}
const saveEdit = () => {
  const idx = data.findIndex(r=>r.id===editForm.id)
  if (idx!==-1){
    const sel = nivelMateriaParaleloOptions.value.find(o => o.id === editForm.nmpId)
    const prof = profesoresCatalog.value.find(p => p.id === editForm.profesorId)
    if (!sel || !prof) return
    data[idx].profesor = prof.nombre
    data[idx].materia = sel.materia
    data[idx].nivel = sel.nivel
    data[idx].paralelo = sel.paralelo
  }
  editVisible.value = false
  aplicarFiltros()
}

const deleteVisible = ref(false)
const deleteRow = ref(null)
const openDelete = (row) => { deleteRow.value = row; deleteVisible.value = true }
const cancelDelete = () => { deleteVisible.value = false; deleteRow.value = null }
const confirmDelete = () => {
  if (deleteRow.value) {
    const idx = data.findIndex(r=>r.id===deleteRow.value.id)
    if (idx!==-1) data[idx].estado = 'baja'
  }
  deleteVisible.value = false
  deleteRow.value = null
  aplicarFiltros()
}

aplicarFiltros()
</script>

<style scoped>
.toolbar { display:flex; gap:12px; align-items:center; margin:12px 0 20px; flex-wrap:wrap; justify-content: space-between; }
.filters { display:flex; gap:12px; align-items:center; flex-wrap:wrap; }
.pager-center { display: inline-flex; gap: 6px; align-items: center; }
</style>
