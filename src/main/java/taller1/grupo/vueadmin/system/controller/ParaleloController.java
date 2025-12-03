package taller1.grupo.vueadmin.system.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import taller1.grupo.vueadmin.common.utils.ResultUtil;
import taller1.grupo.vueadmin.logs.annotation.Log;
import taller1.grupo.vueadmin.system.academico.Paralelo;
import taller1.grupo.vueadmin.system.mapper.ParaleloMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/academico/paralelos")
public class ParaleloController extends ResultUtil {

    private final ParaleloMapper paraleloMapper;

    @Log("Listar paralelos")
    @GetMapping
    public ResponseEntity<Object> list() {
        List<Paralelo> list = paraleloMapper.selectList(null);
        return success(true, list);
    }

    @Log("Crear paralelo")
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody Map<String, Object> body) {
        try {
            String nombre = body.getOrDefault("nombre", "").toString().trim();
            if (nombre.isEmpty()) {
                Map<String, Object> err = new HashMap<>();
                err.put("detail", "El nombre es requerido");
                return fail(false, "El nombre es requerido");
            }
            Integer estado = null;
            Object estObj = body.get("estado");
            if (estObj instanceof Number) {
                estado = ((Number) estObj).intValue();
            } else {
                String estStr = estObj == null ? "" : estObj.toString();
                if ("activo".equalsIgnoreCase(estStr)) estado = 1; else if ("baja".equalsIgnoreCase(estStr)) estado = 0;
            }
            if (estado == null) estado = 1; // por defecto activo

            Paralelo p = new Paralelo();
            p.setNombre(nombre);
            p.setEstado(estado);
            paraleloMapper.insert(p);

            Map<String, Object> res = new HashMap<>();
            res.put("codp", p.getCodp());
            res.put("nombre", p.getNombre());
            res.put("estado", p.getEstado());
            return success(true, res);
        } catch (Exception e) {
            return fail(false, e.getMessage());
        }
    }
}
