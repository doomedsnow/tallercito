<template>
  <div style="padding:16px">
    <div class="toolbar">
      <div class="filters">
        <el-input v-model="search" placeholder="Buscar por materia o alumno" clearable style="max-width: 360px" @keyup.enter="aplicarFiltros" />
        <el-button type="primary" @click="aplicarFiltros">Buscar</el-button>
      </div>
    </div>
    

    <el-table :data="filtrados" stripe style="width:100%">
      <el-table-column prop="nivel" label="Nivel" width="120" />
      <el-table-column prop="materia" label="Materia" min-width="220" />
      <el-table-column prop="alumno" label="Alumno" min-width="220" />
      <el-table-column prop="paralelo" label="Paralelo" width="120" />
      <el-table-column label="Estado" width="160">
        <template #default="scope">
          <div style="display:flex;align-items:center;gap:8px;">
            <el-tag :type="scope.row.estado==='activo' ? 'success' : 'danger'">{{ scope.row.estado }}</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="Modificar" width="120" align="center">
        <template #default="scope">
          <el-tooltip content="Modificar inscripcion" placement="top">
            <el-button type="primary" link @click="openEdit(scope.row)">
              <el-icon><Edit /></el-icon>
            </el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="Eliminar" width="120" align="center">
        <template #default="scope">
          <el-popconfirm title="Confirmar eliminacion?" confirm-button-text="Si" cancel-button-text="No" @confirm="onDelete(scope.row)">
            <template #reference>
              <el-button type="danger" link :disabled="scope.row.estado==='baja'">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- Dialogo: Editar inscripcion -->
    <el-dialog v-model="editVisible" title="Editar inscripcion" width="520px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="140px">
        <el-form-item label="Nivel">
          <el-input v-model="editForm.nivel" />
        </el-form-item>
        <el-form-item label="Materia">
          <el-input v-model="editForm.materia" />
        </el-form-item>
        <el-form-item label="Alumno">
          <el-input v-model="editForm.alumno" />
        </el-form-item>
        <el-form-item label="Paralelo">
          <el-input v-model="editForm.paralelo" />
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
  </div>
  
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { Edit, Delete } from '@element-plus/icons-vue'

const search = ref('')
const inscripciones = reactive([
  { id: 1, alumno: 'Ana Gomez', materia: 'Matematica I', nivel: '1', paralelo: 'A', estado: 'activo' },
  { id: 2, alumno: 'Luis Diaz', materia: 'Fisica I', nivel: '1', paralelo: 'B', estado: 'baja' },
  { id: 3, alumno: 'Pedro Ruiz', materia: 'Programacion', nivel: '2', paralelo: 'C', estado: 'activo' },
])

const criterio = reactive({ q: '' })
const aplicarFiltros = () => { criterio.q = (search.value || '').trim() }
const filtrados = computed(() => {
  const q = (criterio.q || '').toLowerCase()
  return inscripciones.filter(r => {
    return !q || (r.materia && r.materia.toLowerCase().includes(q)) || (r.alumno && r.alumno.toLowerCase().includes(q))
  })
})

aplicarFiltros()

// Editar / eliminar (en memoria)
const editVisible = ref(false)
const editForm = reactive({ id: null, alumno: '', materia: '', nivel: '', paralelo: '' })
const openEdit = (row) => { editForm.id=row.id; editForm.alumno=row.alumno; editForm.materia=row.materia; editForm.nivel=row.nivel; editForm.paralelo=row.paralelo; editVisible.value = true }
const saveEdit = () => {
  const idx = inscripciones.findIndex(r=>r.id===editForm.id)
  if (idx!==-1){
    inscripciones[idx].alumno = (editForm.alumno||'').trim()
    inscripciones[idx].materia = (editForm.materia||'').trim()
    inscripciones[idx].nivel = (editForm.nivel||'').trim()
    inscripciones[idx].paralelo = (editForm.paralelo||'').trim()
  }
  editVisible.value = false
}
const onDelete = (row) => { const idx = inscripciones.findIndex(r=>r.id===row.id); if (idx!==-1) inscripciones[idx].estado = 'baja' }
</script>

<style scoped>
.toolbar { display:flex; gap:12px; align-items:center; margin:12px 0 20px; flex-wrap:wrap; justify-content: space-between; }
.filters { display:flex; gap:12px; align-items:center; flex-wrap:wrap; }
</style>
