package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.example.reading_online.model.pojo.ReadingHistory;

@Mapper
public interface ReadingHistoryMapper extends BaseMapper<ReadingHistory> {
    @Insert("<script>" +
            "INSERT INTO reading_history (user_id, novel_id, chapter_id, progress, last_position, update_time) " +
            "VALUES (#{userId}, #{novelId}, #{chapterId}, #{progress}, #{lastPosition}, #{updateTime}) " +
            "ON DUPLICATE KEY UPDATE " +
            "progress = VALUES(progress), " +
            "last_position = VALUES(last_position), " +
            "update_time = VALUES(update_time)" +
            "</script>")
    int insertOrUpdateByDuplicateKey(ReadingHistory history);
}