package org.fangzy.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName permission
 */
@TableName(value ="permission")
@Data
public class Permission {
    private Integer id;

    private String permissionName;

    private String permissionCode;

    private Date createTime;

    private Date updateTime;
}