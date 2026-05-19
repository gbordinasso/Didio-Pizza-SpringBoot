package com.pizzaria.didiopizza.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class PedidoRepository {
    private final JdbcTemplate db;

    public PedidoRepository(JdbcTemplate db) {
        this.db = db;
    }

    public Integer criarPedido(Integer clienteId, Integer enderecoId, Double total) {
        KeyHolder kh = new GeneratedKeyHolder();
        db.update(c -> {
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pedido (cliente_id, endereco_id, status, total) VALUES (?, ?, 'REGISTRADO', ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, clienteId);
            ps.setObject(2, enderecoId);
            ps.setObject(3, total);
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public void inserirItensPedido(Integer pedidoId, List<Map<String, Object>> itens) {
        for (var item : itens)
            db.update("INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco) VALUES (?, ?, ?, ?)",
                    pedidoId,
                    item.get("produto_id"), item.get("quantidade"), item.get("preco"));
    }

    public List<Map<String, Object>> listarPedidosPorCliente(Integer clienteId) {
        return db.queryForList(
                """
                        SELECT
                            pedido.id,
                            pedido.data,
                            pedido.status,
                            pedido.total,
                            endereco.rua,
                            endereco.numero,
                            endereco.bairro,
                            endereco.cidade,
                            endereco.cep,
                            endereco.complemento
                        FROM pedido
                        INNER JOIN endereco ON pedido.endereco_id = endereco.id
                        WHERE pedido.cliente_id = ?
                        ORDER BY pedido.data DESC
                        """,
                clienteId);
    }


    public Map<String, Object> buscarPedidoPorId(Integer pedidoId, Integer clienteId) {
        var l = db.queryForList("SELECT id, data, status, total FROM pedido WHERE id = ? AND cliente_id = ?", pedidoId,
                clienteId);
        return l.isEmpty() ? null : l.get(0);
    }

    public List<Map<String, Object>> listarItensPedido(Integer pedidoId) {
        return db.queryForList(
                """
                        SELECT
                            produto.nome AS produto,
                            produto.tamanho,
                            pedido_item.quantidade,
                            pedido_item.preco,
                            pedido_item.observacao
                        FROM pedido_item
                        INNER JOIN produto ON pedido_item.produto_id = produto.id
                        WHERE pedido_item.pedido_id = ?
                        """,
                pedidoId);
    }

    public int atualizarStatus(Integer pedidoId, String status) {
        return db.update("UPDATE pedido SET status = ? WHERE id = ?",
                status,
                pedidoId);
    }

    public void inserirHistorico(Integer pedidoId, String status) {
        db.update("INSERT INTO pedido_status_historico (pedido_id, status, data) VALUES (?, ?, NOW())",
                pedidoId,
                status);
    }

    public List<Map<String, Object>> listarPedidosAdmin() {
        return db.queryForList(
                """
                            SELECT pedido.id, pedido.data, pedido.status, pedido.total, endereco.rua, endereco.numero, endereco.bairro, endereco.cidade, endereco.cep, endereco.complemento
                            FROM pedido
                            INNER JOIN endereco ON pedido.endereco_id = endereco.id
                            WHERE status != 'ENTREGUE' OR pedido.data >= NOW() - INTERVAL 2 HOUR ORDER BY data DESC
                        """);
    }
}
