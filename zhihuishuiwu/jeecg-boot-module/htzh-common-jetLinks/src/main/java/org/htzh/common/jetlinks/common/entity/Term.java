package org.htzh.common.jetlinks.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 18:00 2024/10/12
 * @Modifeied By:
 */
@Data
@NoArgsConstructor
public class Term {

    public Term(Type type, Object value, String termType, String column) {
        this.type = type;
        this.value = value;
        this.termType = termType;
        this.column = column;
    }


//    private String type;

    private Object value;

    private String termType;

    private String column;

    @Schema(
            description = "多个条件关联类型",
            defaultValue = "and"
    )
    private Type type;
    @Schema(
            description = "拓展选项"
    )
    private List<String> options;
    @Schema(
            description = "嵌套条件"
    )
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<Term> terms;


    public Term clone() {
        try {
            Term term = (Term)super.clone();
            term.setTermType(this.termType);
            term.setColumn(this.column);
            term.setValue(this.value);
            term.setType(this.type);
//            term.setTerms((List)this.terms.stream().map(Term::clone).collect(Collectors.toList()));
//            term.setOptions(new ArrayList(this.getOptions()));
            return term;
        } catch (Throwable var2) {
            try {
                throw var2;
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static enum Type {
        or,
        and;

        private Type() {
        }
    }


}