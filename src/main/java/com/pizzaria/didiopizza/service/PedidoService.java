package com.pizzaria.didiopizza.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pizzaria.didiopizza.repository.CarrinhoRepository;
import com.pizzaria.didiopizza.repository.EnderecoRepository;
import com.pizzaria.didiopizza.repository.PedidoRepository;

@Service
public class PedidoService {
    private final CarrinhoRepository carrinho;
    private final PedidoRepository pedido;
    private final EnderecoRepository endereco;
    private final LojaService loja;

    public PedidoService(CarrinhoRepository c, PedidoRepository p, EnderecoRepository e, LojaService l) {
        carrinho = c;
        pedido = p;
        endereco = e;
        loja = l;
    }

    @Transactional
    public Integer fecharPedido(Integer clienteId, Integer enderecoId) {
        loja.verificarLojaAberta();
        if (endereco.buscarEnderecoPorId(clienteId, enderecoId) == null)
            throw new RuntimeException("Endereço não encontrado.");

        var car = carrinho.buscarCarrinhoAtivo(clienteId);
        if (car == null)
            throw new RuntimeException("Carrinho vazio.");

        Integer carrinhoId = ((Number) car.get("id")).intValue();

        var itens = carrinho.listarItens(carrinhoId);
        if (itens.isEmpty())
            throw new RuntimeException("Carrinho sem itens.");

        double total = 0;
        for (var item : itens)
            total += Double.parseDouble(String.valueOf(item.get("preco")))
                    * Integer.parseInt(String.valueOf(item.get("quantidade")));

        Integer id = pedido.criarPedido(clienteId, enderecoId, total);

        pedido.inserirHistorico(id, "REGISTRADO");

        pedido.inserirItensPedido(id, itens);

        carrinho.limparCarrinho(carrinhoId);

        return id;
    }

    public List<Map<String, Object>> listarPedidos(Integer clienteId) {
        List<Map<String, Object>> pedidos = pedido.listarPedidosPorCliente(clienteId);

        for (Map<String, Object> p : pedidos) {
            Integer pedidoId = (Integer) p.get("id");

            List<Map<String, Object>> itens = pedido.listarItensPedido(pedidoId);

            p.put("itens", itens);
        }

        return pedidos;
    }

    
    public Map<String, Object> detalharPedido(Integer clienteId, Integer pedidoId) {
        var p = pedido.buscarPedidoPorId(pedidoId, clienteId);
        if (p == null)
            throw new RuntimeException("Pedido não encontrado.");

        p.put("itens", pedido.listarItensPedido(pedidoId));

        return p;
    }

    @Transactional
    public void atualizarStatusPedido(Integer id, String status) {
        status = String.valueOf(status).toUpperCase();

        if (!List.of("REGISTRADO", "PREPARANDO", "EM_ROTA", "ENTREGUE").contains(status))
            throw new RuntimeException("Status inválido.");

        if (pedido.atualizarStatus(id, status) == 0)
            throw new RuntimeException("Pedido não encontrado.");

        pedido.inserirHistorico(id, status);
    }

    public List<Map<String, Object>> listarPedidosAdmin() {
        return pedido.listarPedidosAdmin();
    }
}
