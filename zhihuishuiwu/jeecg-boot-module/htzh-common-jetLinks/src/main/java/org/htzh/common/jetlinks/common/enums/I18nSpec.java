package org.htzh.common.jetlinks.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 支持国际化参数嵌套的国际化编码类。适用于实现国际化表达式的参数也需要国际化的场景。
 *
 * <pre>{@code
 *
 * 国际化表达式携带的参数也需要国际化示例
 * 示例参数:
 *
 * {
 *     "code": "message.scene.term.full_name",
 *     "args": [
 *         {
 *             "defaultMessage": "温度"
 *         },
 *         {
 *             "code": "message.property.recent"
 *         }
 *     ]
 * }
 * 在国际化配置文件中的配置示例:
 * message.scene.term.full_name=属性:{0}/{1}
 * message.property.recent=当前值
 *
 * 国际化完成后的结果为：属性:温度/当前值
 * }</pre>
 *
 * @author bestfeng
 */
@Getter
@Setter
@EqualsAndHashCode
public class I18nSpec implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 国际化编码为空时，表示当前对象不需要国际化。直接返回defaultMessage值
     */
    @Schema(description = "国际化编码")
    private String code;

    @Schema(description = "默认值")
    private Object defaultMessage;

    @Schema(description = "支持国际化的嵌套参数")
    private List<I18nSpec> args;

    public static I18nSpec of(String code, String defaultMessage, Object... args) {
        I18nSpec i18NSpec = new I18nSpec();
        i18NSpec.setCode(code);
        i18NSpec.setDefaultMessage(defaultMessage);
        i18NSpec.setArgs(of(args));
        return i18NSpec;
    }

    public I18nSpec withArgs(String code, String defaultMessage, Object... args) {
        if (CollectionUtils.isEmpty(this.args)) {
            this.setArgs(new ArrayList<>());
        }
        this.getArgs().add(I18nSpec.of(code, defaultMessage, args));
        return this;
    }

    public I18nSpec withArgs(I18nSpec i18NSpec) {
        if (CollectionUtils.isEmpty(this.args)) {
            this.setArgs(new ArrayList<>());
        }
        this.getArgs().add(i18NSpec);
        return this;
    }



    private static List<I18nSpec> of(Object... args) {
        List<I18nSpec> codes = new ArrayList<>();
        for (Object arg : args) {
            if (arg instanceof I18nSpec) {
                codes.add((I18nSpec)arg);
            } else {
                I18nSpec i18NSpec = new I18nSpec();
                i18NSpec.setDefaultMessage(arg);
                codes.add(i18NSpec);
            }
        }
        return codes;
    }




}