import React, { useCallback, useState } from 'react';
import { Link } from 'react-router-dom';
import CreateIcon from '@mui/icons-material/Create';
import { useAuth } from '../../../hooks/useAuth';
import Modal from '../../ui/Modal';
import CadastroPost from '../cadastroPost/CadastroPost';

interface ModalPostagemProps {
  className?: string;
}

function ModalPostagem({ className = 'btn btn-primary' }: ModalPostagemProps) {
  const { token } = useAuth(false);
  const [open, setOpen] = useState(false);
  const fechar = useCallback(() => setOpen(false), []);

  if (token === '') {
    return (
      <Link to="/login" className={className}>
        <CreateIcon /> Entrar para escrever
      </Link>
    );
  }

  return (
    <>
      <button className={className} onClick={() => setOpen(true)}>
        <CreateIcon /> Nova postagem
      </button>
      <Modal open={open} onClose={fechar} title="Nova postagem">
        <CadastroPost onDone={fechar} />
      </Modal>
    </>
  );
}

export default ModalPostagem;
