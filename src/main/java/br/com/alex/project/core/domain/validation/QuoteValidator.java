package br.com.alex.project.core.domain.validation;

public abstract class QuoteValidator {

    private QuoteValidator next;

    public QuoteValidator linkWith(QuoteValidator next) {
        this.next = next;
        return next;
    }

    public abstract void validate(QuoteValidationContext context);

    protected void validateNext(QuoteValidationContext context) {
        if (next != null) {
            next.validate(context);
        }
    }

}
