package Entities;

import java.io.Serializable;

public class TesteEntity implements Serializable{
    private static final long serialVersionUID = 1L;

    private String data;
    private String cpfPaciente;
    private String resultado;

    public TesteEntity() {}

    public TesteEntity(String cpfPaciente, String data, String resultado) {
        this.cpfPaciente = cpfPaciente;
        this.data        = data;
        this.resultado   = resultado;
    }

    public void setData        (String data)        { this.data        = data;        }
    public void setCpfPaciente (String cpfPaciente) { this.cpfPaciente = cpfPaciente; }
    public void setResultado   (String resultado)   { this.resultado   = resultado;   }

    public String getData()        { return data;        }
    public String getCpfPaciente() { return cpfPaciente; }
    public String getResultado()   { return resultado;   }
}