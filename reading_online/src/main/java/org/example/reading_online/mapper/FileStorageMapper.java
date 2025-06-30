package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.reading_online.model.pojo.FileStorage;

import java.util.List;

@Mapper

public interface FileStorageMapper extends BaseMapper<FileStorage> {

    // 自定义方法示例：根据用户ID和文件类型查询
    List<FileStorage> selectByUserAndType(
            @Param("userId") Long userId,
            @Param("fileType") String fileType
    );
}