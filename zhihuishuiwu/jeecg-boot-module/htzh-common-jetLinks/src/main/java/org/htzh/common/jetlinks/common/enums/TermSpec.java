package org.htzh.common.jetlinks.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.common.constants.TermType;

import java.io.Serializable;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@Getter
@Setter
@EqualsAndHashCode
public class TermSpec implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "列名")
    private String column;

    @Schema(description = "列显码")
    private I18nSpec displayCode;

    @Schema(description = "列显示名")
    private String displayName;

    @Schema(description = "条件类型")
    private String termType;

    @Schema(description = "关联类型")
    private Term.Type type;

    @Schema(description = "期望值")
    private Object expected;

    @Schema(description = "实际值")
    private Object actual;

    @Schema(description = "当前条件是否匹配")
    private Boolean matched;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "嵌套条件")
    private List<TermSpec> children;

    private List<String> options;

    private boolean expectIsExpr;

    @Schema(description = "是否为物模型变量")
    private boolean metadata;

    @Schema(description = "触发条件描述")
    private I18nSpec triggerSpec;

    @Schema(description = "实际触发描述")
    private I18nSpec actualSpec;


    public String getTriggerDesc() {
        return toString();
    }


    public static List<TermSpec> of(List<Term> terms) {
        return of(terms, (term, spec) -> {
        });
    }

    public static TermSpec ofTermSpecs(List<TermSpec> termSpecs) {
        TermSpec spec = new TermSpec();
        if (CollectionUtils.isEmpty(termSpecs)) {
            return spec;
        }
        spec.setChildren(new ArrayList<>(termSpecs));
        return spec;
    }

    public static List<TermSpec> of(List<Term> terms, BiConsumer<Term, TermSpec> customizer) {
        if (terms == null) {
            return null;
        }
        return terms
                .stream()
                .map(spec -> of(spec, customizer))
                .collect(Collectors.toList());
    }

    public static TermSpec of(Term term, BiConsumer<Term, TermSpec> customizer) {
        TermSpec spec = new TermSpec();
        spec.setType(term.getType());
        spec.setColumn(term.getColumn());
        spec.setTermType(term.getTermType());
        spec.setExpected(term.getValue());
        spec.setDisplayName(term.getColumn());
//        spec.setOptions(term.getOptions());
//        if (term.getValue() instanceof NativeSql) {
//            spec.setExpectIsExpr(true);
//            //fixme 参数支持?
//            spec.setExpected(((NativeSql) term.getValue()).getSql());
//        }
        customizer.accept(term, spec);
//        spec.children = of(term.getTerms(), customizer);
        return spec;
    }

    public String getTermType() {
        return termType == null ? TermType.eq : termType;
    }

    public Term.Type getType() {
        return type == null ? Term.Type.and : type;
    }


//    public TermSpec copy() {
//        TermSpec spec = FastBeanCopier.copy(this, new TermSpec(), "children");
//        if (this.children != null) {
//            spec.children = this.children.stream().map(TermSpec::copy).collect(Collectors.toList());
//        }
//        return spec;
//    }


    public void compress() {
        List<TermSpec> children = compressChildren();
        if (children != this.children) {
            setChildren(children);
        }
        for (TermSpec child : children) {
            child.compress();
        }
    }


    public void setActual(Object actual) {
        this.actual = actual;
        this.setMatched(null);
    }

    public void setExpected(Object expected) {
        this.expected = expected;
        this.setMatched(null);
    }

    public void setTermType(String termType) {
        this.termType = termType;
        this.setMatched(null);
    }

    //压缩子节点,避免过多嵌套.
    protected List<TermSpec> compressChildren() {
        if (CollectionUtils.isEmpty(children)) {
            return children;
        }
        if (children.size() == 1) {
            TermSpec child = children.get(0);
            if (child.column == null && Objects.equals(child.getTermType(), TermType.eq)) {
                return child.compressChildren();
            }
        }
        return children;
    }
}


