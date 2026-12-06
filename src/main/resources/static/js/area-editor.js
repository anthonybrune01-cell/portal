/*
 * Editor de área de pesca (somente admin).
 * Clique no mapa adiciona vértices; o JSON vai para o campo hidden.
 */
(function () {
    'use strict';

    var elemento = document.getElementById('areaMap');
    if (!elemento || typeof L === 'undefined') {
        return;
    }

    var campo = document.getElementById('coordenadas');
    var contador = document.getElementById('areaPontoCount');
    var botaoDesfazer = document.getElementById('areaDesfazer');
    var botaoLimpar = document.getElementById('areaLimpar');

    var pontos = [];
    try {
        pontos = JSON.parse(elemento.dataset.pontos || '[]');
    } catch (erro) {
        pontos = [];
    }
    if (!Array.isArray(pontos)) {
        pontos = [];
    }

    var mapa = L.map(elemento, { zoomControl: true }).setView([-16.6869, -49.2648], 8);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap'
    }).addTo(mapa);

    var camada = L.layerGroup().addTo(mapa);
    var desenho = null;

    function numero(valor) {
        return Math.round(Number(valor) * 100000) / 100000;
    }

    function atualizar() {
        camada.clearLayers();

        pontos.forEach(function (ponto, indice) {
            L.circleMarker(ponto, {
                radius: 5,
                color: '#0a2a52',
                weight: 2,
                fillColor: '#ffc400',
                fillOpacity: 1
            }).addTo(camada).bindTooltip(String(indice + 1));
        });

        if (desenho) {
            mapa.removeLayer(desenho);
            desenho = null;
        }

        if (pontos.length >= 3) {
            desenho = L.polygon(pontos, {
                color: '#1256b8',
                fillColor: '#1256b8',
                fillOpacity: 0.2,
                weight: 2
            }).addTo(camada);
        } else if (pontos.length === 2) {
            desenho = L.polyline(pontos, {
                color: '#1256b8',
                weight: 2,
                dashArray: '6 4'
            }).addTo(camada);
        }

        campo.value = JSON.stringify(pontos.map(function (ponto) {
            return [numero(ponto[0]), numero(ponto[1])];
        }));

        if (contador) {
            contador.textContent = pontos.length;
        }
        if (botaoDesfazer) {
            botaoDesfazer.disabled = pontos.length === 0;
        }
        if (botaoLimpar) {
            botaoLimpar.disabled = pontos.length === 0;
        }
    }

    mapa.on('click', function (evento) {
        pontos.push([numero(evento.latlng.lat), numero(evento.latlng.lng)]);
        atualizar();
    });

    if (botaoDesfazer) {
        botaoDesfazer.addEventListener('click', function () {
            pontos.pop();
            atualizar();
        });
    }

    if (botaoLimpar) {
        botaoLimpar.addEventListener('click', function () {
            pontos = [];
            atualizar();
        });
    }

    if (pontos.length > 0) {
        mapa.fitBounds(L.latLngBounds(pontos).pad(0.35));
    }

    atualizar();
})();
