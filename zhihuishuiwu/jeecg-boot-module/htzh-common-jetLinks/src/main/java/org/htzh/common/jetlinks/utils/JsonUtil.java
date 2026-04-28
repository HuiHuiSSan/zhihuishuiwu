package org.htzh.common.jetlinks.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Term;

import java.util.List;

/**
 * JSON 工具类
 * 用于处理特殊的 JSON 序列化需求
 */
public class JsonUtil {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 将 Term 对象转换为 JSON 字符串，如果 terms 字段为 null 则不包含该字段
     * 
     * @param term Term 对象
     * @return JSON 字符串
     * @throws JsonProcessingException JSON 处理异常
     */
    public static String termToJsonWithoutNullTerms(Term term) throws JsonProcessingException {
        if (term == null) {
            return null;
        }
        
        ObjectNode node = objectMapper.createObjectNode();
        
        // 添加非 null 字段
        if (term.getValue() != null) {
            node.set("value", objectMapper.valueToTree(term.getValue()));
        }
        
        if (term.getTermType() != null) {
            node.put("termType", term.getTermType());
        }
        
        if (term.getColumn() != null) {
            node.put("column", term.getColumn());
        }
        
        if (term.getType() != null) {
            node.put("type", term.getType().name());
        }
        
        // 只有当 options 不为 null 且不为空时才添加
        if (term.getOptions() != null && !term.getOptions().isEmpty()) {
            node.set("options", objectMapper.valueToTree(term.getOptions()));
        }
        
        // 只有当 terms 不为 null 且不为空时才添加
        if (term.getTerms() != null && !term.getTerms().isEmpty()) {
            // 递归处理嵌套的 Term 对象
            node.set("terms", objectMapper.valueToTree(term.getTerms().stream()
                    .map(t -> {
                        try {
                            return objectMapper.readTree(termToJsonWithoutNullTerms(t));
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .collect(java.util.stream.Collectors.toList())));
        }
        
        return objectMapper.writeValueAsString(node);
    }
    
    /**
     * 将 CommonRequestParam 对象转换为 JSON 字符串，
     * 如果 terms 字段为 null 则不包含该字段
     * 
     * @param param CommonRequestParam 对象
     * @return JSON 字符串
     * @throws JsonProcessingException JSON 处理异常
     */
    public static String commonRequestParamToJsonWithoutNullTerms(CommonRequestParam param) throws JsonProcessingException {
        if (param == null) {
            return null;
        }
        
        ObjectNode node = objectMapper.createObjectNode();
        
        // 添加非 null 字段
        if (param.getPageIndex() != null) {
            node.put("pageIndex", param.getPageIndex());
        }
        
        if (param.getPageSize() != null) {
            node.put("pageSize", param.getPageSize());
        }
        
        if (param.getPaging() != null) {
            node.put("paging", param.getPaging());
        }
        
        if (param.getSorts() != null) {
            node.set("sorts", objectMapper.valueToTree(param.getSorts()));
        }
        
        // 只有当 terms 不为 null 且不为空时才添加
        if (param.getTerms() != null && !param.getTerms().isEmpty()) {
            // 递归处理嵌套的 Term 对象
            node.set("terms", objectMapper.valueToTree(param.getTerms().stream()
                    .map(t -> {
                        try {
                            return objectMapper.readTree(termToJsonWithoutNullTerms(t));
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .collect(java.util.stream.Collectors.toList())));
        }
        
        return objectMapper.writeValueAsString(node);
    }
    
    /**
     * 将 Term 列表转换为 JSON 字符串，每个 Term 都应用上述规则
     * 
     * @param terms Term 列表
     * @return JSON 字符串
     * @throws JsonProcessingException JSON 处理异常
     */
    public static String termsToJsonWithoutNullTerms(List<Term> terms) throws JsonProcessingException {
        return objectMapper.writeValueAsString(terms);
    }
}