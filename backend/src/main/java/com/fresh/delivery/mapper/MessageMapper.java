package com.fresh.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fresh.delivery.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 获取两人之间的消息（最近100条）
     */
    @Select("SELECT * FROM messages WHERE deleted=0 " +
            "AND ((sender_id=#{aId} AND sender_role=#{aRole} AND receiver_id=#{bId} AND receiver_role=#{bRole}) " +
            "  OR (sender_id=#{bId} AND sender_role=#{bRole} AND receiver_id=#{aId} AND receiver_role=#{aRole})) " +
            "ORDER BY created_at ASC LIMIT 100")
    List<Message> getHistory(@Param("aId") Long aId, @Param("aRole") Integer aRole,
                             @Param("bId") Long bId, @Param("bRole") Integer bRole);

    /**
     * 标记消息为已读
     */
    @Update("UPDATE messages SET is_read=1 WHERE deleted=0 " +
            "AND receiver_id=#{myId} AND receiver_role=#{myRole} " +
            "AND sender_id=#{fromId} AND sender_role=#{fromRole} AND is_read=0")
    void markRead(@Param("myId") Long myId, @Param("myRole") Integer myRole,
                  @Param("fromId") Long fromId, @Param("fromRole") Integer fromRole);

    /**
     * 获取会话列表（每个对话方的最新一条消息）
     * 先用子查询按"对话对"分组取 MAX(id)，再 JOIN 取完整记录，兼容 only_full_group_by
     */
    @Select("SELECT m.* FROM messages m " +
            "INNER JOIN ( " +
            "  SELECT MAX(id) AS maxId " +
            "  FROM messages " +
            "  WHERE deleted=0 " +
            "    AND ( (sender_id=#{myId} AND sender_role=#{myRole}) " +
            "       OR (receiver_id=#{myId} AND receiver_role=#{myRole}) ) " +
            "  GROUP BY " +
            "    LEAST(sender_id, receiver_id), " +
            "    GREATEST(sender_id, receiver_id), " +
            "    LEAST(sender_role, receiver_role), " +
            "    GREATEST(sender_role, receiver_role) " +
            ") t ON m.id = t.maxId " +
            "ORDER BY m.created_at DESC " +
            "LIMIT 50")
    List<Message> getConversations(@Param("myId") Long myId, @Param("myRole") Integer myRole);

    /**
     * 未读消息总数
     */
    @Select("SELECT COUNT(*) FROM messages WHERE deleted=0 AND receiver_id=#{myId} AND receiver_role=#{myRole} AND is_read=0")
    int unreadCount(@Param("myId") Long myId, @Param("myRole") Integer myRole);

    /**
     * 每个发送方的未读数（用于会话列表角标）
     */
    @Select("SELECT sender_id AS senderId, sender_role AS senderRole, COUNT(*) AS cnt " +
            "FROM messages " +
            "WHERE deleted=0 AND receiver_id=#{myId} AND receiver_role=#{myRole} AND is_read=0 " +
            "GROUP BY sender_id, sender_role")
    List<java.util.Map<String, Object>> unreadPerSender(@Param("myId") Long myId, @Param("myRole") Integer myRole);
}
