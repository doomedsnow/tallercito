<template>
  <div style="padding: 16px">
    

    <div class="toolbar">
      <div class="filters">
        <el-input v-model="search" placeholder="Buscar por nombre de paralelo" clearable style="max-width: 320px" @keyup.enter="onEnter" />
        <el-radio-group v-model="estado" @change="onEstadoChange">
          <el-radio-button label="activos">activos</el-radio-button>
          <el-radio-button label="bajas">bajas</el-radio-button>
          <el-radio-button label="Todos">Todos</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="aplicarFiltros">Buscar</el-button>
      </div>
      <div class="pager-center">
        <el-button size="small" @click="prevPage" :disabled="currentPage <= 1">Anterior</el-button>
        <template v-for="n in totalPages" :key="n">
          <el-button
            size="small"
            :type="currentPage === n ? 'primary' : 'default'"
            :plain="currentPage !== n"
            @click="onPageChange(n)"
          >
            {{ n }}
          </el-button>
        </template>
        <el-button size="small" type="primary" @click="nextPage" :disabled="currentPage >= totalPages">Siguiente</el-button>
      </div>
      <div>
        <el-button type="success" @click="openCreate">
          <el-icon style="margin-right:6px"><Plus /></el-icon>
          Nuevo paralelo
        </el-button>
      </div>
    </div>

    <el-table :data="paginados" stripe style="width: 100%">
      <el-table-column prop="nombre" label="Paralelo" min-width="200" />
      <el-table-column prop="estado" label="Estado" min-width="160">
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
          <el-tooltip content="Modificar paralelo" placement="top">
            <el-button type="primary" link @click="onModificar(scope.row)">
              <el-icon><Edit /></el-icon>
            </el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="Habilitar" width="120" align="center">
        <template #default="scope">
          <template v-if="scope.row.estado === 'baja'">
            <el-tooltip content="Habilitar paralelo" placement="top">
              <el-button type="success" link @click="openEnable(scope.row)">
                <el-icon><SwitchButton /></el-icon>
              </el-button>
            </el-tooltip>
          </template>
          <template v-else>
            <el-tooltip content="Ya activo" placement="top">
              <span style="opacity:.4;">
                <el-icon><SwitchButton /></el-icon>
              </span>
            </el-tooltip>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="Eliminar" width="120" align="center">
        <template #default="scope">
          <el-tooltip content="Dar de baja paralelo" placement="top">
            <el-button type="danger" link @click="openDelete(scope.row)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </el-tooltip>
        </template>
      </el-table-column>
    </el-table>

    <div style="display:flex;justify-content:flex-end;margin-top:12px;">
      <el-pagination background layout="prev, pager, next" :current-page="currentPage" :page-size="pageSize" :total="filtrados.length" @current-change="onPageChange" />
    </div>


    <el-dialog v-model="editVisible" title="Modificar paralelo" width="500px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="Nombre">
          <el-input v-model="editForm.nombre" placeholder="Nombre del paralelo" />
        </el-form-item>
        <el-form-item label="Estado">
          <el-radio-group v-model="editForm.estado">
            <el-radio-button label="activo">activo</el-radio-button>
            <el-radio-button label="baja">baja</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelEdit">Cancelar</el-button>
          <el-popconfirm title="¿Confirmar modificacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveEdit">
            <template #reference>
              <el-button type="primary">Modificar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="createVisible" title="Nuevo paralelo" width="500px" :close-on-click-modal="false">
      <el-form :model="createForm" label-width="120px">
        <el-form-item label="Nombre">
          <el-input v-model="createForm.nombre" placeholder="Nombre del paralelo" />
        </el-form-item>
        <el-form-item label="Estado">
          <el-radio-group v-model="createForm.estado">
            <el-radio-button label="activo">activo</el-radio-button>
            <el-radio-button label="baja">baja</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelCreate">Cancelar</el-button>
          <el-popconfirm title="¿Confirmar guardado?" confirm-button-text="Si" cancel-button-text="No" @confirm="saveCreate">
            <template #reference>
              <el-button type="primary">Guardar</el-button>
            </template>
          </el-popconfirm>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="deleteVisible" title="Confirmacion" width="420px" :close-on-click-modal="false">
      <div>¿Dar de baja este paralelo?</div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelDelete">Cancelar</el-button>
          <el-button type="danger" @click="confirmDelete">Aceptar</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="enableVisible" title="Confirmacion" width="420px" :close-on-click-modal="false">
      <div>¿Habilitar este paralelo dado de baja?</div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelEnable">Cancelar</el-button>
          <el-button type="success" @click="confirmEnable">Aceptar</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { CircleCheckFilled, CircleCloseFilled, Edit, Delete, SwitchButton, Plus } from '@element-plus/icons-vue'

const search = ref('')
const estado = ref('Todos')

const paralelos = reactive([
  { id: 1, nombre: 'Paralelo A', estado: 'activo' },
  { id: 2, nombre: 'Paralelo B', estado: 'baja' },
  { id: 3, nombre: 'Paralelo C', estado: 'activo' },
  { id: 4, nombre: 'Paralelo D', estado: 'baja' },
])

const criterio = reactive({ nombre: '', estado: 'Todos' })
const aplicarFiltros = () => {
  criterio.nombre = (search.value || '').trim()
  criterio.estado = estado.value
  currentPage.value = 1
}
const onEnter = () => aplicarFiltros()
const onEstadoChange = () => aplicarFiltros()

const filtrados = computed(() => {
  const texto = (criterio.nombre || '').toLowerCase()
  const est = criterio.estado
  return paralelos.filter(p => {
    const byName = !texto || p.nombre.toLowerCase().includes(texto)
    const byEstado = est === 'Todos' || (est === 'activos' && p.estado === 'activo') || (est === 'bajas' && p.estado === 'baja')
    return byName && byEstado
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

const editVisible = ref(false)
const editForm = reactive({ id: null, nombre: '', estado: 'activo' })
const onModificar = (row) => { editForm.id = row.id; editForm.nombre = row.nombre; editForm.estado = row.estado; editVisible.value = true }
const cancelEdit = () => { editVisible.value = false }
const saveEdit = () => {
  const nombre = (editForm.nombre || '').trim()
  if (!nombre) return
  const idx = paralelos.findIndex(p => p.id === editForm.id)
  if (idx !== -1) { paralelos[idx].nombre = nombre; paralelos[idx].estado = editForm.estado }
  editVisible.value = false
  aplicarFiltros()
}

const onEliminar = (row) => { const idx = paralelos.findIndex(p => p.id === row.id); if (idx !== -1) { paralelos[idx].estado = 'baja'; aplicarFiltros() } }
const onHabilitar = (row) => { const idx = paralelos.findIndex(p => p.id === row.id); if (idx !== -1) { paralelos[idx].estado = 'activo'; aplicarFiltros() } }

const createVisible = ref(false)
const createForm = reactive({ nombre: '', estado: 'activo' })
const openCreate = () => { createForm.nombre = ''; createForm.estado = 'activo'; createVisible.value = true }
const cancelCreate = () => { createVisible.value = false }
import request from '../../utils/request'
const saveCreate = async () => {
  const nombre = (createForm.nombre || '').trim()
  if (!nombre) return
  try {
    const payload = { nombre, estado: createForm.estado === 'activo' ? 1 : 0 }
    const res = await request.post('/api/academico/paralelos', payload)
    // Backend envía { success, data }
    const d = res && res.data ? res.data : res
    const id = (d && (d.codp || d.id)) || paralelos.reduce((m,p)=>Math.max(m,p.id),0)+1
    paralelos.unshift({ id, nombre: d && d.nombre ? d.nombre : nombre, estado: createForm.estado })
  } catch (e) {
    // Fallback en memoria si falla
    const nextId = paralelos.reduce((max, p) => Math.max(max, p.id), 0) + 1
    paralelos.unshift({ id: nextId, nombre, estado: createForm.estado })
  }
  createVisible.value = false
  aplicarFiltros()
}

const deleteVisible = ref(false)
const deleteRow = ref(null)
const openDelete = (row) => { deleteRow.value = row; deleteVisible.value = true }
const cancelDelete = () => { deleteVisible.value = false; deleteRow.value = null }
const confirmDelete = () => { if (deleteRow.value) onEliminar(deleteRow.value); deleteVisible.value = false; deleteRow.value = null }

const enableVisible = ref(false)
const enableRow = ref(null)
const openEnable = (row) => { enableRow.value = row; enableVisible.value = true }
const cancelEnable = () => { enableVisible.value = false; enableRow.value = null }
const confirmEnable = () => { if (enableRow.value) onHabilitar(enableRow.value); enableVisible.value = false; enableRow.value = null }

aplicarFiltros()
</script>

<style scoped>
.toolbar { display:flex; gap:12px; align-items:center; margin:12px 0 20px; flex-wrap:wrap; justify-content: space-between; }
.filters { display:flex; gap:12px; align-items:center; flex-wrap:wrap; }
h2 { margin: 0 0 12px 0; }
</style>
