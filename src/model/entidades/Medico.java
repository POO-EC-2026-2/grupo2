package model.entidades;

import java.text.SimpleDateFormat;
import java.util.Date;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;

@DatabaseTable(tableName = "Medico")
public class Medico extends Usuario
{
    
    @DatabaseField
    private String especialidade;
    
    @DatabaseField
    private String crm;
    
    @DatabaseField
    private String ufcrm;
    
     public static final String[] UFS = {"AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES",
        "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS",
        "RO", "RR", "SC", "SP", "SE", "TO"};//UFS válidas atuação
        
        
    @Override
    protected int idadeMinima() { 
        return 18; 
    }   
    
     public void setufcrm(String ufcrm) {
        if (ufcrm == null) {
            throw new IllegalArgumentException("UF do CRM é obrigatória.");
        }
        String u = ufcrm.trim().toUpperCase();
        boolean valida = false;
        for (String sigla : UFS) {
            if (sigla.equals(u)) {
                valida = true;
            }
        }
        if (!valida) {
            throw new IllegalArgumentException("UF inválida: " + ufcrm);
        }
        this.ufcrm = u;
    }
    
    
    public String getCRM(){
        return crm;
    }
    
    public String getEspecialidade(){
        if (especialidade == null) {
            return "";
        }
        return especialidade;
    }
    
    public void setEspecialidade(String especialidade){
        if (especialidade == null || especialidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Especialidade é obrigatória.");
        }
        this.especialidade = especialidade.trim();
    }
    
    public String getufcrm(){
        return ufcrm;
    }

        public void setCRM(String crm) {
        if (crm == null || crm.trim().isEmpty()) {
            throw new IllegalArgumentException("CRM é obrigatório.");
        }
        String c = crm.trim().replace(".", "").replace(" ", "");
        if (c.isEmpty() || c.length() > 10) {
            throw new IllegalArgumentException("CRM deve ter de 1 a 10 dígitos.");
        }
        for (int i = 0; i < c.length(); i++) {
            if (!Character.isDigit(c.charAt(i))) {
                throw new IllegalArgumentException("CRM deve conter apenas números.");
            }
        }
        if (Long.parseLong(c) == 0) {
            throw new IllegalArgumentException("CRM não pode ser zero.");
        }
        this.crm = c;
    }
    
}
