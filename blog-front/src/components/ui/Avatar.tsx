import React, { useState } from 'react';
import '../postagens/postCard/PostCard.css';

/** Foto da pessoa ou, sem foto, a inicial do nome */
function Avatar({ nome, foto }: { nome: string; foto?: string }) {
    const [falhou, setFalhou] = useState(false);
    if (foto && !falhou) return <img src={foto} alt="" className="avatar" onError={() => setFalhou(true)} />;
    return <span className="avatar avatar-fallback" aria-hidden="true">{nome.charAt(0).toUpperCase()}</span>;
}

export default Avatar;
