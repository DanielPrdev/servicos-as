function abrirModal() {
    const modal = document.getElementById('modal');
    if (modal) {
        modal.style.display = 'flex';
    }
}

function abrirExportar() {
    const modal = document.getElementById('modalExportar');
    if (modal) {
        modal.style.display = 'flex';
    }
}

function abrirDetalhes(card) {
    const cliente = card.dataset.cliente;
    const endereco = card.dataset.endereco;
    const descricao = card.dataset.descricao || 'Não informada';
    const data = card.dataset.data;
    const hora = card.dataset.hora;
    const valor = card.dataset.valor;
    const id = card.dataset.id;
    const periodo = card.dataset.periodo;

    document.getElementById('detalhesCliente').textContent = cliente;
    document.getElementById('detalhesClienteText').textContent = cliente;
    document.getElementById('detalhesEnderecoText').textContent = endereco;
    document.getElementById('detalhesDescricaoText').textContent = descricao;
    document.getElementById('detalhesDataText').textContent = data;
    document.getElementById('detalhesHoraText').textContent = hora;
    document.getElementById('detalhesValorText').textContent = 'R$ ' + valor;

    const formExcluir = document.getElementById('formExcluirDetalhes');
    formExcluir.action = '/atividades/' + id + '/excluir';
    formExcluir.innerHTML = '<input type="hidden" name="periodo" value="' + periodo + '"><button type="submit" class="btn btn-danger" aria-label="Apagar"><img src="/lixeira-xmark.svg" alt="" class="btn-icon" aria-hidden="true"> Apagar</button>';

    const modal = document.getElementById('modalDetalhes');
    if (modal) {
        modal.style.display = 'flex';
    }
}

function fecharModal(id) {
    const modal = document.getElementById(id);
    if (modal) {
        modal.style.display = 'none';
    }
}

function selecionarExportar(botao) {
    const filtros = document.querySelectorAll('[data-action="selecionarExportar"]');
    filtros.forEach(item => item.classList.remove('ativo'));

    botao.classList.add('ativo');
    const downloadLink = document.getElementById('downloadPdf');
    if (downloadLink) {
        downloadLink.href = '/atividades/exportar?periodo=' + botao.dataset.periodo;
    }
}

function confirmarEnvio() {
    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', function (event) {
            const mensagem = form.dataset.confirm;
            if (mensagem && !window.confirm(mensagem)) {
                event.preventDefault();
            }
        });
    });

    document.querySelector('form[action="/atividades"]')?.addEventListener('submit', function () {
        const inputValor = this.querySelector('input[name="valor"]');
        if (inputValor) {
            inputValor.value = inputValor.value.replace(',', '.');
        }
    });
}

function aplicarMascaraValor(input) {
    input.addEventListener('input', function () {
        let value = this.value.replace(/\D/g, '');
        if (value.length === 0) {
            this.value = '';
        } else if (value.length === 1) {
            this.value = '0,0' + value;
        } else if (value.length === 2) {
            this.value = '0,' + value;
        } else {
            const inteira = value.slice(0, -2);
            const centavos = value.slice(-2);
            const inteiraFormatada = parseInt(inteira, 10).toString();
            this.value = inteiraFormatada + ',' + centavos;
        }
    });
}

function inicializarDashboard() {
    document.querySelectorAll('[data-action="abrirModal"]').forEach(el => {
        el.addEventListener('click', abrirModal);
    });

    document.querySelectorAll('[data-action="abrirDetalhes"]').forEach(el => {
        el.addEventListener('click', function () {
            abrirDetalhes(this);
        });
    });

    document.querySelectorAll('[data-action="abrirExportar"]').forEach(el => {
        el.addEventListener('click', abrirExportar);
    });

    document.querySelectorAll('[data-action="fecharModal"]').forEach(el => {
        el.addEventListener('click', function () {
            fecharModal(this.dataset.target);
        });
    });

    document.querySelectorAll('[data-action="selecionarExportar"]').forEach(el => {
        el.addEventListener('click', function () {
            selecionarExportar(this);
        });
    });

    const inputValor = document.querySelector('input[name="valor"]');
    if (inputValor) {
        aplicarMascaraValor(inputValor);
    }

    confirmarEnvio();
}

document.addEventListener('DOMContentLoaded', inicializarDashboard);
