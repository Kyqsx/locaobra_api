package com.locaobra.dto.response;

import com.locaobra.entity.Cliente;
import java.time.LocalDateTime;

public class ClienteResponse {

    private Long id;
    private String nome;
    private String cpfCnpj;
    private String email;
    private String telefone;
    private String endereco;
    private Boolean ativo;
    private LocalDateTime criadoEm;

    public static ClienteResponse from(Cliente c) {
        ClienteResponse r = new ClienteResponse();
        r.id = c.getId();
        r.nome = c.getNome();
        r.cpfCnpj = c.getCpfCnpj();
        r.email = c.getEmail();
        r.telefone = c.getTelefone();
        r.endereco = c.getEndereco();
        r.ativo = c.getAtivo();
        r.criadoEm = c.getCriadoEm();
        return r;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCpfCnpj() { return cpfCnpj; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getEndereco() { return endereco; }
    public Boolean getAtivo() { return ativo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
