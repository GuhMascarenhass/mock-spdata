package br.com.mock.spdata.model;

import java.util.ArrayList;
import java.util.List;

public class RetornoResultados {
    private final List<Long> examesImportados = new ArrayList<>();
    private final List<ExameErro> examesComErro = new ArrayList<>();
    public List<Long> getExamesImportados(){return examesImportados;}
    public List<ExameErro> getExamesComErro(){return examesComErro;}
}
