import { useEffect, useState } from 'react'
import { obterPerfil } from '../services/api.js'
import Avatar from './comum/Avatar.jsx'

const NOMES_ORIGEM = {
  ACADEMICA: 'Notas',
  AUTO_DECLARADA: 'Auto-declarada',
  MISTA: 'Notas + auto-declaração',
  DESCONHECIDA: 'Sem dados',
}

function descreverItem(item) {
  if (item.tipo === 'NOTA') {
    return item.fonte + ': nota ' + item.nota + ' (peso ' + item.peso + ')'
  }
  return 'Questionário: nível ' + item.nivel + ' (peso ' + item.peso.toFixed(2) + ')'
}

// Perfil do estudante, com a explicação de cada competência ("Porquê este valor?")
function PerfilPagina({ estudante }) {
  const [perfil, setPerfil] = useState(null)
  const [explicacoesAbertas, setExplicacoesAbertas] = useState({})
  const [erro, setErro] = useState('')

  async function carregar() {
    try {
      setErro('')
      setPerfil(await obterPerfil(estudante.id))
    } catch (excecao) {
      setPerfil(null)
      setErro(excecao.message)
    }
  }

  useEffect(() => {
    carregar()
  }, [estudante.id])

  function alternarExplicacao(codigo) {
    setExplicacoesAbertas({ ...explicacoesAbertas, [codigo]: !explicacoesAbertas[codigo] })
  }

  const maturidade = perfil ? Math.round(perfil.maturidade * 100) : 0

  return (
    <div>
      <div className="perfil-topo">
        <Avatar nome={estudante.nome} tamanho={52} />
        <div className="perfil-identidade">
          <h2>{estudante.nome}</h2>
          <p>
            N.º {estudante.numeroAluno} · {estudante.curso} · {estudante.anoCurricular}.º ano
          </p>
          <button className="secundario" onClick={carregar}>
            Atualizar
          </button>
        </div>
        {perfil && (
          <div className="maturidade" title="Maturidade do perfil">
            <strong>{maturidade}%</strong>
            <span>maturidade</span>
          </div>
        )}
      </div>
      {erro && <p className="erro">{erro}</p>}

      {perfil && perfil.maturidade === 0 && (
        <p className="nota-informativa">Ainda sem notas: o perfil vem do questionário (cold start).</p>
      )}

      {perfil && (
        <div className="grelha-competencias">
          {perfil.competencias.map((competencia) => (
            <div key={competencia.codigo} className="competencia">
              <div className="cabecalho">
                <div>
                  <span className="codigo">{competencia.codigo}</span>
                  <strong>{competencia.nome}</strong>
                </div>
                <span className={'origem ' + competencia.origem}>{NOMES_ORIGEM[competencia.origem]}</span>
              </div>

              {competencia.nivel === null ? (
                <p className="sem-dados">Sem dados para esta competência</p>
              ) : (
                <div>
                  <div className="nivel">
                    <strong>{Math.round(competencia.nivel)}</strong>
                    <span>/ 100</span>
                  </div>
                  <div className="barra">
                    <div className="enchimento" style={{ width: competencia.nivel + '%' }}></div>
                  </div>
                  <p className="confianca">Confiança {Math.round(competencia.confianca * 100)}%</p>
                </div>
              )}

              {competencia.explicacao.length > 0 && (
                <div>
                  <button className="ligacao" onClick={() => alternarExplicacao(competencia.codigo)}>
                    {explicacoesAbertas[competencia.codigo] ? 'Esconder explicação' : 'Porquê este valor?'}
                  </button>
                  {explicacoesAbertas[competencia.codigo] && (
                    <ul className="explicacao">
                      {competencia.explicacao.map((item, indice) => (
                        <li key={indice}>{descreverItem(item)}</li>
                      ))}
                    </ul>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default PerfilPagina
