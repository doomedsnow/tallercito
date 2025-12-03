package taller1.grupo.vueadmin.system.academico;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "paralelo", schema = "academico")
public class Paralelo {
    @TableId(type = IdType.AUTO)
    private Integer codp;
    private String nombre;
    private Integer estado; // 1 = activo, 0 = baja
}

