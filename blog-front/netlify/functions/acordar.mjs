/*
 * O plano gratuito do Render desliga a API após 15 minutos sem acesso, e ligar de novo leva até 1 minuto.
 * Esta função agendada do Netlify acessa a API a cada 10 minutos, das 8h às 23h de Brasília, para ela não dormir.
 * De madrugada ela dorme: as 750 horas gratuitas por mês são divididas com os outros projetos da conta no Render.
 * A página do Swagger é leve e não consulta o banco, então o Neon pode continuar dormindo.
 */
const API_PADRAO = 'https://fabyblogg.onrender.com';

export default async () => {
    const api = process.env.REACT_APP_API_URL || API_PADRAO;
    try {
        // funções agendadas têm 30 s de limite; mesmo sem esperar a resposta, a API já começa a ligar
        const resposta = await fetch(`${api}/swagger-ui/index.html`, { signal: AbortSignal.timeout(25000) });
        console.log(`API respondeu ${resposta.status}`);
    } catch (erro) {
        console.log(`API ainda não respondeu: ${erro.message}`);
    }
};

// horário em UTC: 11h às 2h equivale a 8h às 23h em Brasília
export const config = { schedule: '*/10 0-1,11-23 * * *' };
