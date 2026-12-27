import React from 'react';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import Compartilhar from './Compartilhar';
import Postagem from '../../../models/Postagem';

const post = { id: 7, titulo: 'Café & livros' } as Postagem;
const URL_POST = 'http://localhost/postagem/7';
const definir = (alvo: object, nome: string, value: unknown) =>
    Object.defineProperty(alvo, nome, { value, configurable: true, writable: true });

afterEach(() => {
    definir(navigator, 'share', undefined);
    definir(window, 'matchMedia', undefined);
});

test('no computador, oferece WhatsApp, LinkedIn e copiar o link', async () => {
    const writeText = jest.fn().mockResolvedValue(undefined);
    definir(navigator, 'clipboard', { writeText });
    render(<Compartilhar post={post} />);

    fireEvent.click(screen.getByRole('button', { name: 'Compartilhar' }));
    expect(screen.getByRole('link', { name: 'WhatsApp' })).toHaveAttribute(
        'href',
        `https://wa.me/?text=${encodeURIComponent(`Café & livros\n${URL_POST}`)}`
    );
    expect(screen.getByRole('link', { name: 'LinkedIn' }).getAttribute('href')).toContain(encodeURIComponent(URL_POST));

    fireEvent.click(screen.getByRole('button', { name: 'Copiar link' }));
    await waitFor(() => expect(writeText).toHaveBeenCalledWith(URL_POST));
    expect(screen.queryByText('WhatsApp')).not.toBeInTheDocument();
});

test('no celular, abre o compartilhamento do aparelho', async () => {
    const share = jest.fn().mockResolvedValue(undefined);
    definir(navigator, 'share', share);
    definir(window, 'matchMedia', () => ({ matches: true }));
    render(<Compartilhar post={post} compacto />);

    fireEvent.click(screen.getByRole('button', { name: 'Compartilhar' }));
    await waitFor(() => expect(share).toHaveBeenCalledWith(expect.objectContaining({ url: URL_POST })));
    expect(screen.queryByText('WhatsApp')).not.toBeInTheDocument();
});
