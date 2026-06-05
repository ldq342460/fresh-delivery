package com.fresh.delivery.service;

import com.fresh.delivery.entity.Rider;

import java.util.List;
import java.util.Map;

public interface RiderService {

    Rider getInfo(Long riderId);
    void updateInfo(Long riderId, Map<String, String> body);
    Map<String, Object> toggleOnline(Long riderId);

    /** 可抢单列表（status=3 且无骑手） */
    List<Map<String, Object>> availableOrders();

    /** 我的任务列表 */
    List<Map<String, Object>> myOrders(Long riderId, Integer status);

    /** 订单详情 */
    Map<String, Object> orderDetail(Long orderId, Long riderId);

    /** 抢单 */
    void grabOrder(Long orderId, Long riderId);

    /** 放弃订单 */
    void dropOrder(Long orderId, Long riderId);

    /**
     * 确认取货（支持上传取货照片）
     * @param pickupPhoto 取货照片 URL，可为 null
     */
    void pickup(Long orderId, Long riderId, String pickupPhoto);

    /** 确认送达（上传送达照片） */
    void deliver(Long orderId, Long riderId, String photo);

    /** 标记配送异常 */
    void exception(Long orderId, Long riderId, String remark);

    /** 骑手统计数据 */
    Map<String, Object> statistics(Long riderId);
}
