<template>
  <div style="padding:16px">
    <div class="toolbar">
      <div class="filters">
        <el-input v-model="search" placeholder="Buscar por nombre de nivel" clearable style="max-width: 320px" @keyup.enter="aplicarFiltros" />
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
        <el-button type="success" @click="openCreate">
          <el-icon style="margin-right:6px"><Plus /></el-icon>
          Nuevo nivel
        </el-button>
      </div>
    </div>

    <el-table :data="paginados" stripe style="width:100%">
      <el-table-column prop="nombre" label="Nivel" min-width="200" />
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
      <el-table-column label="Modificar" width="110" align="center">
        <template #default="scope">
          <el-button type="primary" link @click="openEdit(scope.row)">
            <el-icon><Edit /></el-icon>
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="Habilitar" width="110" align="center">
        <template #default="scope">
          <template v-if="scope.row.estado==='baja'">
            <el-button type="success" link @click="openEnable(scope.row)">
              <el-icon><SwitchButton /></el-icon>
            </el-button>
          </template>
          <template v-else>
            <span style="opacity:.35;">
              <el-icon><SwitchButton /></el-icon>
            </span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="Eliminar" width="110" align="center">
        <template #default="scope">
          <el-button type="danger" link :disabled="scope.row.estado==='baja'" @click="openDelete(scope.row)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="display:flex;justify-content:center;margin-top:12px;">
      <el-pagination background layout="prev, pager, next" :current-page="currentPage" :page-size="pageSize" :total="filtrados.length" @current-change="onPageChange" />
    </div>

    <!-- Crear nivel -->
    <el-dialog v-model="createVisible" title="Nuevo nivel" width="420px" :close-on-click-modal="false">
      <el-form :model="createForm" label-width="140px">
        <el-form-item label="Nombre del nivel">
          <el-input v-model="createForm.nombre" />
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

    <!-- Editar nivel -->
    <el-dialog v-model="editVisible" title="Editar nivel" width="420px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="140px">
        <el-form-item label="Nombre del nivel">
          <el-input v-model="editForm.nombre" />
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

    <!-- Eliminar nivel -->
    <el-dialog v-model="deleteVisible" title="Eliminar nivel" width="420px" :close-on-click-modal="false">
      <div>
        <p>Seguro de eliminar el nivel <strong>{{ deleteRow ? deleteRow.nombre : '' }}</strong>?</p>
      </div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelDelete">Cancelar</el-button>
          <el-button type="danger" @click="confirmDelete">Aceptar</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Habilitar nivel -->
    <el-dialog v-model="enableVisible" title="Habilitar nivel" width="420px" :close-on-click-modal="false">
      <div>
        <p>Seguro de habilitar el nivel <strong>{{ enableRow ? enableRow.nombre : '' }}</strong>?</p>
      </div>
      <template #footer>
        <span class="dialog-footer" style="display:inline-flex;gap:8px;">
          <el-button @click="cancelEnable">Cancelar</el-button>
          <el-button type="primary" @click="confirmEnable">Aceptar</el-button>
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

const niveles = reactive([
  { id: 1, nombre: 'Nivel 1', estado: 'activo' },
  { id: 2, nombre: 'Nivel 2', estado: 'baja' },
  { id: 3, nombre: 'Nivel 3', estado: 'activo' },
])

const criterio = reactive({ nombre: '', estado: 'Todos' })
const aplicarFiltros = () => { criterio.nombre = (search.value || '').trim(); criterio.estado = estado.value; currentPage.value = 1 }

const filtrados = computed(() => {
  const texto = (criterio.nombre || '').toLowerCase()
  const est = criterio.estado
  return niveles.filter(n => {
    const byName = !texto || n.nombre.toLowerCase().includes(texto)
    const byEstado = est === 'Todos' || (est === 'activos' && n.estado === 'activo') || (est === 'bajas' && n.estado === 'baja')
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

const createVisible = ref(false)
const createForm = reactive({ nombre: '', estado: 'activo' })
const openCreate = () => { createForm.nombre = ''; createVisible.value = true }
const saveCreate = () => {
  const nombre = (createForm.nombre || '').trim()
  if (!nombre) return
  const nextId = niveles.reduce((m, it) => Math.max(m, it.id || 0), 0) + 1
  niveles.unshift({ id: nextId, nombre, estado: 'activo' })
  createVisible.value = false
  aplicarFiltros()
}

const editVisible = ref(false)
const editForm = reactive({ id: null, nombre: '' })
const openEdit = (row) => { editForm.id=row.id; editForm.nombre=row.nombre; editVisible.value = true }
const saveEdit = () => {
  const idx = niveles.findIndex(n=>n.id===editForm.id)
  if (idx!==-1){
    const nombre = (editForm.nombre||'').trim()
    if (!nombre) return
    niveles[idx].nombre = nombre
  }
  editVisible.value = false
  aplicarFiltros()
}

const deleteVisible = ref(false)
const deleteRow = ref(null)
const openDelete = (row) => { deleteRow.value = row; deleteVisible.value = true }
const cancelDelete = () => { deleteVisible.value = false; deleteRow.value = null }
const confirmDelete = () => { if (deleteRow.value) { const idx = niveles.findIndex(n=>n.id===deleteRow.value.id); if (idx!==-1) niveles[idx].estado='baja' } deleteVisible.value=false; deleteRow.value=null; aplicarFiltros() }

const enableVisible = ref(false)
const enableRow = ref(null)
const openEnable = (row) => { enableRow.value = row; enableVisible.value = true }
const cancelEnable = () => { enableVisible.value = false; enableRow.value = null }
const confirmEnable = () => { if (enableRow.value) { const idx = niveles.findIndex(n=>n.id===enableRow.value.id); if (idx!==-1) niveles[idx].estado='activo' } enableVisible.value=false; enableRow.value=null; aplicarFiltros() }

aplicarFiltros()
</script>

<style scoped>
.toolbar { display:flex; gap:12px; align-items:center; margin:12px 0 20px; flex-wrap:wrap; justify-content: space-between; }
.filters { display:flex; gap:12px; align-items:center; flex-wrap:wrap; }
.pager-center { display: inline-flex; gap: 6px; align-items: center; }
</style>

