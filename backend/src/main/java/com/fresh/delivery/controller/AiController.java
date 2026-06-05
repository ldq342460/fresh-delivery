package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.delivery.entity.Product;
import com.fresh.delivery.mapper.ProductMapper;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    @Value("${deepseek.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ProductMapper productMapper;

    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String MODEL = "deepseek-chat";

    private static final String CHAT_SYSTEM =
            "你是社区生鲜配送平台「鲜到家」的智能客服小助手🤖。你能帮用户了解商品信息、" +
            "配送政策（30分钟送达）、退款流程，也能根据用户的烹饪需求推荐商品。" +
            "回答简洁友好，不超过150字，适当使用emoji增加亲切感。" +
            "若用户询问具体订单状态，引导其在「我的订单」页面查看或联系人工客服。";

    private static final String DESC_SYSTEM =
            "你是专业的生鲜商品文案师。根据商品名称和规格，生成一段吸引人的商品介绍，" +
            "60-80字左右，突出新鲜度、口感、产地或营养价值，语言自然生动。" +
            "只输出商品介绍正文，不要加标题或多余说明。";

    private static final String MENU_SYSTEM =
            "你是专业的食材搭配师。根据用户想做的菜肴，从提供的商品列表中推荐合适的食材。" +
            "格式：①简短说明推荐思路（1句）②列出推荐食材（商品名+建议购买量）" +
            "③简单烹饪提示（1-2句）。若商品列表中无合适食材请如实告知。回答控制在200字以内。";

    /** AI 智能客服 */
    @PostMapping("/chat")
    public R<?> chat(@RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, String>> messages = (List<Map<String, String>>) body.get("messages");
            if (messages == null || messages.isEmpty()) return R.fail("消息不能为空");
            List<Map<String, String>> all = new ArrayList<>();
            all.add(Map.of("role", "system", "content", CHAT_SYSTEM));
            all.addAll(messages);
            return R.ok(callDeepSeek(all, 300));
        } catch (Exception e) {
            log.error("AI客服调用失败: {}", e.getMessage());
            return R.fail("AI服务暂时不可用，请稍后再试");
        }
    }

    /** AI 生成商品描述 */
    @PostMapping("/generate-description")
    public R<?> generateDescription(@RequestBody Map<String, String> body) {
        try {
            String name = body.getOrDefault("name", "").trim();
            if (name.isEmpty()) return R.fail("商品名称不能为空");
            String spec = body.getOrDefault("spec", "").trim();
            String unit = body.getOrDefault("unit", "").trim();
            String userMsg = "商品名称：" + name;
            if (!spec.isEmpty()) userMsg += "，规格：" + spec;
            if (!unit.isEmpty()) userMsg += "，单位：" + unit;
            userMsg += "。请生成商品介绍。";
            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content", DESC_SYSTEM),
                    Map.of("role", "user", "content", userMsg)
            );
            return R.ok(callDeepSeek(messages, 150));
        } catch (Exception e) {
            log.error("AI生成描述失败: {}", e.getMessage());
            return R.fail("AI服务暂时不可用");
        }
    }

    /** AI 生成促销文案 */
    @PostMapping("/generate-promotion")
    public R<?> generatePromotion(@RequestBody Map<String, Object> body) {
        try {
            String type = (String) body.getOrDefault("type", "满减券");
            String value = body.getOrDefault("value", "").toString().trim();
            String minAmount = body.getOrDefault("minAmount", "").toString().trim();
            String system = "你是专业的电商促销文案师，擅长为生鲜配送平台创作简洁吸引人的优惠活动名称。" +
                    "根据提供的优惠信息，生成一个活动名称（10-16字以内），突出实惠感和紧迫感，风格活泼，适合展示在优惠券卡片上。" +
                    "只输出名称本身，不加任何解释和标点。";
            String userMsg = "优惠类型：" + type;
            if (!value.isEmpty()) userMsg += "，优惠值：" + value;
            if (!minAmount.isEmpty() && !"0".equals(minAmount)) userMsg += "，满" + minAmount + "元可用";
            userMsg += "。请生成优惠券名称。";
            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content", system),
                    Map.of("role", "user", "content", userMsg)
            );
            return R.ok(callDeepSeek(messages, 50));
        } catch (Exception e) {
            log.error("AI生成促销文案失败: {}", e.getMessage());
            return R.fail("AI服务暂时不可用");
        }
    }

    /** AI 差评回复建议 */
    @PostMapping("/reply-suggestion")
    public R<?> replySuggestion(@RequestBody Map<String, Object> body) {
        try {
            String content = (String) body.getOrDefault("content", "");
            int rating = body.get("rating") != null ? Integer.parseInt(body.get("rating").toString()) : 1;
            String system = "你是专业的电商商家客服，擅长处理差评回复。请根据用户的评价内容，生成一段专业、真诚、有建设性的商家回复，" +
                    "字数控制在60-100字，语气诚恳，先致歉，再解释或承诺改进，最后邀请再次光顾。只输出回复正文，不要加引号或标题。";
            String userMsg = "用户评分：" + rating + "星\n用户评价：" + (content.isEmpty() ? "（未填写内容）" : content);
            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content", system),
                    Map.of("role", "user", "content", userMsg)
            );
            return R.ok(callDeepSeek(messages, 150));
        } catch (Exception e) {
            log.error("AI差评回复建议失败: {}", e.getMessage());
            return R.fail("AI服务暂时不可用");
        }
    }

    /** AI 智能菜单推荐 */
    @PostMapping("/menu-recommend")
    public R<?> menuRecommend(@RequestBody Map<String, Object> body) {
        try {
            String demand = (String) body.get("demand");
            if (demand == null || demand.trim().isEmpty()) return R.fail("请描述您的烹饪需求");
            Long merchantId = body.get("merchantId") != null
                    ? Long.parseLong(body.get("merchantId").toString()) : null;

            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                    .eq(Product::getStatus, 1).gt(Product::getStock, 0);
            if (merchantId != null) wrapper.eq(Product::getMerchantId, merchantId);
            List<Product> products = productMapper.selectList(wrapper);

            String productList = products.stream()
                    .map(p -> p.getName()
                            + (p.getSpec() != null && !p.getSpec().isEmpty() ? "(" + p.getSpec() + ")" : "")
                            + " ¥" + p.getPrice()
                            + "/" + (p.getUnit() != null ? p.getUnit() : "份"))
                    .collect(Collectors.joining("、"));

            String userMsg = "用户需求：" + demand.trim()
                    + "\n\n当前可购商品：" + (productList.isEmpty() ? "暂无在售商品" : productList);

            List<Map<String, String>> messages = List.of(
                    Map.of("role", "system", "content", MENU_SYSTEM),
                    Map.of("role", "user", "content", userMsg)
            );
            return R.ok(callDeepSeek(messages, 400));
        } catch (Exception e) {
            log.error("AI菜单推荐失败: {}", e.getMessage());
            return R.fail("AI服务暂时不可用");
        }
    }

    @SuppressWarnings("unchecked")
    private String callDeepSeek(List<Map<String, String>> messages, int maxTokens) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        Map<String, Object> req = new HashMap<>();
        req.put("model", MODEL);
        req.put("messages", messages);
        req.put("max_tokens", maxTokens);
        req.put("temperature", 0.7);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(req, headers);
        ResponseEntity<Map> resp = restTemplate.postForEntity(API_URL, entity, Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.getBody().get("choices");
        Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
        return (String) msg.get("content");
    }
}
