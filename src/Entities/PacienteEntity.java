package Entities;

import java.io.Serializable;

public class PacienteEntity implements Serializable{
    private static final long serialVersionUID = 1L;

    private String nome;
    private String cpf;
    private String dataNasc;
    private String cidade;
    private String estado;
    private byte[] foto;

    public PacienteEntity() {}

    public PacienteEntity (String nome, String cpf, String dataNasc, String cidade, String estado) {
        this.nome     = nome;
        this.cpf      = cpf;
        this.dataNasc = dataNasc;
        this.cidade   = cidade;
        this.estado   = estado;
    }

    public PacienteEntity(int id, String nome, String cpf, String dataNasc, String cidade, String estado, byte[] foto) {
        this.nome     = nome;
        this.cpf      = cpf;
        this.dataNasc = dataNasc;
        this.cidade   = cidade;
        this.estado   = estado;
        this.foto     = foto;
    }

    public void setNome     (String nome    ) { this.nome     = nome;     }
    public void setCpf      (String cpf     ) { this.cpf      = cpf;      }
    public void setDataNasc (String dataNasc) { this.dataNasc = dataNasc; }
    public void setCidade   (String cidade  ) { this.cidade   = cidade;   }
    public void setEstado   (String estado  ) { this.estado   = estado;   }
    public void setFoto     (byte[] foto    ) { this.foto     = foto;     }

    public String getNome     () { return nome;     }
    public String getCpf      () { return cpf;      }
    public String getDataNasc () { return dataNasc; }
    public String getCidade   () { return cidade;   }
    public String getEstado   () { return estado;   }
    public byte[] getFoto     () { return foto;     }
}