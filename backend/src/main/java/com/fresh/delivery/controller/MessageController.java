package com.fresh.delivery.controller;

import com.fresh.delivery.entity.Message;
import com.fresh.delivery.entity.Merchant;
import com.fresh.delivery.entity.Rider;
import com.fresh.delivery.entity.User;
import com.fresh.delivery.mapper.MessageMapper;
import com.fresh.delivery.mapper.MerchantMapper;
import com.fresh.delivery.mapper.RiderMapper;
import com.fresh.delivery.mapper.UserMapper;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageMapper   messageMapper;
    private final UserMapper      userMapper;
    private final MerchantMapper  merchantMapper;
    private final RiderMapper     riderMapper;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** 从 JWT GrantedAuthority 推断角色数字（1=用户 2=商户 3=骑手），权威来源，不依赖前端传参 */
    private int currentUserRole() {
        return SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .findFirst()
                .map(a -> {
                    String r = a.getAuthority().toUpperCase();
                    if (r.contains("MERCHANT")) return 2;
                    if (r.contains("RIDER"))    return 3;
                    return 1;
                }).orElse(1);
    }

    /** 根据角色和ID查询显示名称 */
    private String resolveName(Integer role, Long id) {
        try {
            if (role == 1) {
                User u = userMapper.selectById(id);
                return u != null ? (u.getNickname() != null ? u.getNickname() : "用户" + id) : "用户" + id;
            } else if (role == 2) {
                Merchant m = merchantMapper.selectById(id);
                return m != null ? m.getName() : "商户" + id;
            } else if (role == 3) {
                Rider r = riderMapper.selectById(id);
                return r != null ? r.getName() : "骑手" + id;
            }
        } catch (Exception ignored) {}
        return "用户" + id;
    }

    /**
     * 获取聊天记录（同时标记已读）
     * GET /api/messages?toId=1&toRole=2&myRole=1
     */
    @GetMapping
    public R<?> history(@RequestParam Long toId,
                        @RequestParam Integer toRole,
                        @RequestParam(defaultValue = "1") Integer myRole) {
        Long myId   = currentUserId();
        int  myRoleJwt = currentUserRole();   // 从 JWT 取，权威
        List<Message> list = messageMapper.getHistory(myId, myRoleJwt, toId, toRole);
        messageMapper.markRead(myId, myRoleJwt, toId, toRole);
        // isMine 由后端用 JWT role 权威判断，不信任前端传来的 myRole
        List<Map<String, Object>> result = list.stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id",           m.getId());
            item.put("senderId",     m.getSenderId());
            item.put("senderRole",   m.getSenderRole());
            item.put("receiverId",   m.getReceiverId());
            item.put("receiverRole", m.getReceiverRole());
            item.put("content",      m.getContent());
            item.put("createdAt",    m.getCreatedAt());
            item.put("orderId",      m.getOrderId());
            item.put("isMine",       m.getSenderId().equals(myId) && m.getSenderRole().equals(myRoleJwt));
            return item;
        }).collect(Collectors.toList());
        return R.ok(result);
    }

    /**
     * 发送消息
     * POST /api/messages
     */
    @PostMapping
    public R<?> send(@RequestBody Map<String, Object> body) {
        Long myId = currentUserId();
        int  myRoleJwt = currentUserRole();   // 从 JWT 取，不信任前端传参
        Message msg = new Message();
        msg.setSenderId(myId);
        msg.setSenderRole(myRoleJwt);
        msg.setReceiverId(Long.valueOf(body.get("receiverId").toString()));
        msg.setReceiverRole(((Number) body.get("receiverRole")).intValue());
        msg.setContent(body.get("content").toString());
        msg.setMsgType(1);
        msg.setIsRead(0);
        msg.setOrderId(body.get("orderId") != null ? Long.valueOf(body.get("orderId").toString()) : null);
        msg.setCreatedAt(LocalDateTime.now());
        msg.setDeleted(0);
        messageMapper.insert(msg);
        return R.ok(msg);
    }

    /**
     * 获取会话列表，含真实名称和每会话未读数
     * GET /api/messages/conversations?myRole=2
     */
    @GetMapping("/conversations")
    public R<?> conversations(@RequestParam(defaultValue = "1") Integer myRole) {
        Long myId      = currentUserId();
        int  myRoleJwt = currentUserRole();
        List<Message> convs = messageMapper.getConversations(myId, myRoleJwt);

        // 每会话未读数：key = "peerId_peerRole"
        List<Map<String, Object>> unreadList = messageMapper.unreadPerSender(myId, myRoleJwt);
        Map<String, Integer> unreadMap = new HashMap<>();
        for (Map<String, Object> u : unreadList) {
            String key = u.get("senderId") + "_" + u.get("senderRole");
            unreadMap.put(key, ((Number) u.get("cnt")).intValue());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Message m : convs) {
            boolean iSent = m.getSenderId().equals(myId) && m.getSenderRole().equals(myRoleJwt);
            Long   peerId   = iSent ? m.getReceiverId()   : m.getSenderId();
            Integer peerRole = iSent ? m.getReceiverRole() : m.getSenderRole();

            String peerName = resolveName(peerRole, peerId);
            int unread = unreadMap.getOrDefault(peerId + "_" + peerRole, 0);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("peerId",      peerId);
            item.put("peerRole",    peerRole);
            item.put("peerName",    peerName);
            item.put("lastContent", m.getContent());
            item.put("createdAt",   m.getCreatedAt());
            item.put("unread",      unread);
            result.add(item);
        }
        return R.ok(result);
    }

    /**
     * 未读消息总数
     * GET /api/messages/unread?myRole=1
     */
    @GetMapping("/unread")
    public R<?> unread(@RequestParam(defaultValue = "1") Integer myRole) {
        Long myId      = currentUserId();
        int  myRoleJwt = currentUserRole();
        return R.ok(Map.of("count", messageMapper.unreadCount(myId, myRoleJwt)));
    }
}
