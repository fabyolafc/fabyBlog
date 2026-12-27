import React from 'react';
import { render } from '@testing-library/react';
import { TextoFormatado, textoPuro } from './formatacao';

const html = (texto: string) => render(<TextoFormatado texto={texto} />).container.innerHTML;

test('negrito, itálico, título, listas e citação', () => {
    expect(html('Um **forte *e leve***')).toContain('<strong>forte ');
    expect(html('*leve*')).toBe('<p><em>leve</em></p>');
    expect(html('## Título\ntexto')).toBe('<h2>Título</h2><p>texto</p>');
    expect(html('- a\n- b\n\n1. c')).toBe('<ul><li>a</li><li>b</li></ul><ol><li>c</li></ol>');
    expect(html('> cita')).toBe('<blockquote>cita</blockquote>');
});

test('texto comum mantém parágrafos, quebras de linha e asteriscos soltos', () => {
    expect(html('um\ndois\n\ntrês')).toBe('<p>um<br>dois</p><p>três</p>');
    expect(html('2 * 3 * 4')).toBe('<p>2 * 3 * 4</p>');
});

test('links só com http, https ou mailto; HTML vira texto', () => {
    expect(html('[site](https://a.com)')).toContain('href="https://a.com"');
    expect(html('veja https://a.com/x.')).toContain('href="https://a.com/x"');
    expect(html('[x](javascript:alert(1))')).not.toContain('<a');
    expect(html('<img src=x onerror=alert(1)>')).not.toContain('<img');
});

test('resumo sem as marcas', () => {
    expect(textoPuro('## Oi\n- **a** [b](https://c.com) *d*')).toBe('Oi\na b d');
});
