package org.fangzy.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName role
 */
@TableName(value ="role")
@Data
public class Role {
    private Integer id;

    private String roleName;

    private String roleCode;

    private Date createTime;

    private Date updateTime;
}