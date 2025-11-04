package br.com.dio.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
public class Money {
    private final List<br.com.dio.model.MoneyAudit> history = new ArrayList<>();
    public Money(final br.com.dio.model.MoneyAudit history){
        this.history.add(history);

    }
    public void addHistory(final br.com.dio.model.MoneyAudit history){
        this.history.add(history);
    }
}
