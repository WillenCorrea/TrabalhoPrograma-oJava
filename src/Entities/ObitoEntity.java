package Entities;

import java.io.Serializable;

public class ObitoEntity implements Serializable{
    private static final long serialVersionUID = 1L;
    
    private String cpfPaciente;
    private String data;

    public ObitoEntity() {}

    public ObitoEntity(String cpfPaciente, String data) {
        this.cpfPaciente = cpfPaciente;
        this.data        = data;
    }

    public void setCpfPaciente(String cpfPaciente) { this.cpfPaciente = cpfPaciente; }
    public void setData       (String data       ) { this.data        = data;        }

    public String getCpfPaciente() { return cpfPaciente; }
    public String getData()        { return data;        }
}