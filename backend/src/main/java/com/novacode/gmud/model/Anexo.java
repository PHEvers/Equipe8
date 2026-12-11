package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "anexo")
public class Anexo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarefa_id")
    private Tarefa tarefa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kanban_card_id")
    private KanbanCard kanbanCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timesheet_item_id")
    private TimesheetItem timesheetItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enviado_por", nullable = false)
    private AppUser enviadoPor;

    @Column(name = "categoria", nullable = false, length = 40)
    private String categoria = "EVIDENCIA";

    @Column(name = "nome_arquivo", nullable = false, length = 255)
    private String nomeArquivo;

    @Column(name = "url_armazenamento", nullable = false, columnDefinition = "TEXT")
    private String urlArmazenamento;

    @Column(name = "mime_type", length = 120)
    private String mimeType;

    @Column(name = "tamanho_bytes")
    private Long tamanhoBytes;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public Anexo() {
    }

    public Anexo(UUID id, Tarefa tarefa, KanbanCard kanbanCard, TimesheetItem timesheetItem, AppUser enviadoPor,
                 String categoria, String nomeArquivo, String urlArmazenamento, String mimeType, Long tamanhoBytes,
                 String descricao, OffsetDateTime criadoEm) {
        this.id = id;
        this.tarefa = tarefa;
        this.kanbanCard = kanbanCard;
        this.timesheetItem = timesheetItem;
        this.enviadoPor = enviadoPor;
        this.categoria = categoria != null ? categoria : "EVIDENCIA";
        this.nomeArquivo = nomeArquivo;
        this.urlArmazenamento = urlArmazenamento;
        this.mimeType = mimeType;
        this.tamanhoBytes = tamanhoBytes;
        this.descricao = descricao;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public KanbanCard getKanbanCard() { return kanbanCard; }
    public void setKanbanCard(KanbanCard kanbanCard) { this.kanbanCard = kanbanCard; }
    public TimesheetItem getTimesheetItem() { return timesheetItem; }
    public void setTimesheetItem(TimesheetItem timesheetItem) { this.timesheetItem = timesheetItem; }
    public AppUser getEnviadoPor() { return enviadoPor; }
    public void setEnviadoPor(AppUser enviadoPor) { this.enviadoPor = enviadoPor; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getNomeArquivo() { return nomeArquivo; }
    public void setNomeArquivo(String nomeArquivo) { this.nomeArquivo = nomeArquivo; }
    public String getUrlArmazenamento() { return urlArmazenamento; }
    public void setUrlArmazenamento(String urlArmazenamento) { this.urlArmazenamento = urlArmazenamento; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public Long getTamanhoBytes() { return tamanhoBytes; }
    public void setTamanhoBytes(Long tamanhoBytes) { this.tamanhoBytes = tamanhoBytes; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Anexo anexo)) return false;
        return Objects.equals(id, anexo.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}