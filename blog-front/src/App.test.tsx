import React from 'react';
import { render, screen } from '@testing-library/react';
import App from './App';
import { api } from './services/Service';

test('visitante vê o início do blog e as postagens sem entrar na conta', async () => {
    const post = { id: 1, titulo: 'Um café e uma página', texto: 'Um **bom** livro.', data: '2026-01-02T10:00:00', midias: [] };
    api.defaults.adapter = async (config) => ({
        data: config.url?.startsWith('/temas') ? [] : { itens: [post], pagina: 0, total: 1, ultima: true },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
    });

    render(<App />);

    expect(await screen.findByText('Um café e uma página')).toBeInTheDocument();
    expect(screen.getByText('Um bom livro.')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Entrar' })).toBeInTheDocument();
    expect(screen.queryByText('Sair')).not.toBeInTheDocument();
});
