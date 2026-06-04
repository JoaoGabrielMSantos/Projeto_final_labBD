import os

def create_der_svg(filepath):
    svg_content = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1000 700" width="100%" height="100%">
  <defs>
    <style>
      .title { font-family: 'Segoe UI', Arial, sans-serif; font-size: 20px; font-weight: bold; fill: #2C3E50; }
      .entity-title { font-family: 'Segoe UI', Arial, sans-serif; font-size: 14px; font-weight: bold; fill: #FFFFFF; }
      .entity-text { font-family: 'Segoe UI', Arial, sans-serif; font-size: 12px; fill: #2C3E50; }
      .relation-text { font-family: 'Segoe UI', Arial, sans-serif; font-size: 11px; fill: #7F8C8D; font-style: italic; }
      .cardinality { font-family: 'Segoe UI', Arial, sans-serif; font-size: 12px; font-weight: bold; fill: #E74C3C; }
      .entity-box { fill: #ECF0F1; stroke: #34495E; stroke-width: 2px; rx: 5px; }
      .entity-header { fill: #34495E; stroke: #34495E; stroke-width: 2px; rx: 5px; }
      .relation-diamond { fill: #FFF; stroke: #E67E22; stroke-width: 2px; }
      .line { stroke: #7F8C8D; stroke-width: 1.5px; fill: none; }
      .line-primary { stroke: #2980B9; stroke-dasharray: 4; }
      .attribute-circle { fill: #FFF; stroke: #2980B9; stroke-width: 1.5px; }
      .pk-circle { fill: #F1C40F; stroke: #D68910; stroke-width: 1.5px; }
    </style>
  </defs>

  <rect width="100%" height="100%" fill="#FAFAFA"/>
  
  <text x="50" y="45" class="title">Modelo Conceitual (DER) - SisReserva</text>

  <!-- USUARIO -->
  <g transform="translate(100, 150)">
    <rect width="160" height="130" class="entity-box"/>
    <rect width="160" height="30" class="entity-header"/>
    <text x="80" y="20" text-anchor="middle" class="entity-title">USUARIO</text>
    <text x="15" y="55" class="entity-text"># id (PK)</text>
    <text x="15" y="75" class="entity-text">o nome</text>
    <text x="15" y="95" class="entity-text">o email</text>
    <text x="15" y="115" class="entity-text">o telefone, perfil</text>
  </g>

  <!-- SALA -->
  <g transform="translate(100, 450)">
    <rect width="160" height="130" class="entity-box"/>
    <rect width="160" height="30" class="entity-header"/>
    <text x="80" y="20" text-anchor="middle" class="entity-title">SALA</text>
    <text x="15" y="55" class="entity-text"># id (PK)</text>
    <text x="15" y="75" class="entity-text">o nome (UNIQUE)</text>
    <text x="15" y="95" class="entity-text">o capacidade</text>
    <text x="15" y="115" class="entity-text">o tipo, localizacao</text>
  </g>

  <!-- AGENDAMENTO -->
  <g transform="translate(520, 300)">
    <rect width="180" height="150" class="entity-box"/>
    <rect width="180" height="30" class="entity-header"/>
    <text x="90" y="20" text-anchor="middle" class="entity-title">AGENDAMENTO</text>
    <text x="15" y="55" class="entity-text"># id (PK)</text>
    <text x="15" y="75" class="entity-text">o data_reserva</text>
    <text x="15" y="95" class="entity-text">o hora_inicio</text>
    <text x="15" y="115" class="entity-text">o hora_fim</text>
    <text x="15" y="135" class="entity-text">o status, objetivo</text>
  </g>

  <!-- EQUIPAMENTO -->
  <g transform="translate(800, 310)">
    <rect width="160" height="130" class="entity-box"/>
    <rect width="160" height="30" class="entity-header"/>
    <text x="80" y="20" text-anchor="middle" class="entity-title">EQUIPAMENTO</text>
    <text x="15" y="55" class="entity-text"># id (PK)</text>
    <text x="15" y="75" class="entity-text">o nome</text>
    <text x="15" y="95" class="entity-text">o patrimonio (UQ)</text>
    <text x="15" y="115" class="entity-text">o status</text>
  </g>

  <!-- RELACIONAMENTOS (Losangos) -->
  
  <!-- Rel 1: Usuario - Agendamento -->
  <line x1="260" y1="215" x2="380" y2="215" class="line"/>
  <line x1="380" y1="215" x2="610" y2="300" class="line"/>
  <polygon points="380,200 410,215 380,230 350,215" class="relation-diamond"/>
  <text x="380" y="219" text-anchor="middle" class="relation-text">realiza</text>
  <text x="270" y="210" class="cardinality">1</text>
  <text x="590" y="290" class="cardinality">N</text>

  <!-- Rel 2: Sala - Agendamento -->
  <line x1="260" y1="515" x2="380" y2="515" class="line"/>
  <line x1="380" y1="515" x2="610" y2="450" class="line"/>
  <polygon points="380,500 410,515 380,530 350,515" class="relation-diamond"/>
  <text x="380" y="519" text-anchor="middle" class="relation-text">recebe</text>
  <text x="270" y="510" class="cardinality">1</text>
  <text x="590" y="468" class="cardinality">N</text>

  <!-- Rel 3: Agendamento - Equipamento -->
  <line x1="700" y1="375" x2="800" y2="375" class="line"/>
  <polygon points="750,360 775,375 750,390 725,375" class="relation-diamond"/>
  <text x="750" y="379" text-anchor="middle" class="relation-text">aloca</text>
  <text x="710" y="365" class="cardinality">N</text>
  <text x="785" y="365" class="cardinality">N</text>

</svg>"""
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(svg_content)

def create_logical_svg(filepath):
    svg_content = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1000 700" width="100%" height="100%">
  <defs>
    <style>
      .title { font-family: 'Segoe UI', Arial, sans-serif; font-size: 20px; font-weight: bold; fill: #2C3E50; }
      .table-title { font-family: 'Segoe UI', Arial, sans-serif; font-size: 13px; font-weight: bold; fill: #FFFFFF; }
      .column-name { font-family: 'Segoe UI', Arial, sans-serif; font-size: 11px; fill: #2C3E50; }
      .column-type { font-family: 'Segoe UI', Arial, sans-serif; font-size: 10px; fill: #7F8C8D; }
      .key-text { font-family: 'Segoe UI', Arial, sans-serif; font-size: 10px; font-weight: bold; fill: #D35400; }
      .table-box { fill: #FFF; stroke: #2980B9; stroke-width: 1.5px; rx: 3px; }
      .table-header { fill: #2980B9; stroke: #2980B9; stroke-width: 1.5px; rx: 3px; }
      .line { stroke: #7F8C8D; stroke-width: 1.5px; fill: none; }
      .line-fk { stroke: #E74C3C; stroke-width: 1.5px; stroke-dasharray: 2; fill: none; }
      .marker-dot { fill: #E74C3C; }
    </style>
  </defs>

  <rect width="100%" height="100%" fill="#FAFAFA"/>
  
  <text x="50" y="45" class="title">Modelo Lógico (Relacional) - SisReserva</text>

  <!-- TABELA: usuarios -->
  <g transform="translate(80, 120)">
    <rect width="210" height="140" class="table-box"/>
    <rect width="210" height="28" class="table-header"/>
    <text x="15" y="19" class="table-title">usuarios</text>
    
    <text x="15" y="50" class="key-text">PK</text>
    <text x="45" y="50" class="column-name">id</text>
    <text x="140" y="50" class="column-type">INTEGER</text>

    <text x="45" y="70" class="column-name">nome</text>
    <text x="140" y="70" class="column-type">VARCHAR(100)</text>

    <text x="15" y="90" class="key-text">UQ</text>
    <text x="45" y="90" class="column-name">email</text>
    <text x="140" y="90" class="column-type">VARCHAR(100)</text>

    <text x="45" y="110" class="column-name">telefone</text>
    <text x="140" y="110" class="column-type">VARCHAR(20)</text>

    <text x="45" y="130" class="column-name">perfil</text>
    <text x="140" y="130" class="column-type">VARCHAR(20)</text>
    
    <line x1="0" y1="28" x2="210" y2="28" stroke="#2980B9" stroke-width="1"/>
  </g>

  <!-- TABELA: salas -->
  <g transform="translate(80, 420)">
    <rect width="210" height="140" class="table-box"/>
    <rect width="210" height="28" class="table-header"/>
    <text x="15" y="19" class="table-title">salas</text>

    <text x="15" y="50" class="key-text">PK</text>
    <text x="45" y="50" class="column-name">id</text>
    <text x="140" y="50" class="column-type">INTEGER</text>

    <text x="15" y="70" class="key-text">UQ</text>
    <text x="45" y="70" class="column-name">nome</text>
    <text x="140" y="70" class="column-type">VARCHAR(100)</text>

    <text x="45" y="90" class="column-name">capacidade</text>
    <text x="140" y="90" class="column-type">INTEGER</text>

    <text x="45" y="110" class="column-name">tipo</text>
    <text x="140" y="110" class="column-type">VARCHAR(50)</text>

    <text x="45" y="130" class="column-name">localizacao</text>
    <text x="140" y="130" class="column-type">VARCHAR(100)</text>
  </g>

  <!-- TABELA: agendamentos -->
  <g transform="translate(420, 240)">
    <rect width="220" height="200" class="table-box"/>
    <rect width="220" height="28" class="table-header"/>
    <text x="15" y="19" class="table-title">agendamentos</text>

    <text x="15" y="50" class="key-text">PK</text>
    <text x="45" y="50" class="column-name">id</text>
    <text x="140" y="50" class="column-type">INTEGER</text>

    <text x="15" y="70" class="key-text">FK</text>
    <text x="45" y="70" class="column-name">usuario_id</text>
    <text x="140" y="70" class="column-type">INTEGER</text>

    <text x="15" y="90" class="key-text">FK</text>
    <text x="45" y="90" class="column-name">sala_id</text>
    <text x="140" y="90" class="column-type">INTEGER</text>

    <text x="45" y="110" class="column-name">data_reserva</text>
    <text x="140" y="110" class="column-type">TEXT</text>

    <text x="45" y="130" class="column-name">hora_inicio</text>
    <text x="140" y="130" class="column-type">TEXT</text>

    <text x="45" y="150" class="column-name">hora_fim</text>
    <text x="140" y="150" class="column-type">TEXT</text>

    <text x="45" y="170" class="column-name">status</text>
    <text x="140" y="170" class="column-type">TEXT</text>

    <text x="45" y="190" class="column-name">objetivo</text>
    <text x="140" y="190" class="column-type">TEXT</text>
  </g>

  <!-- TABELA: agendamento_equipamentos (N:N) -->
  <g transform="translate(730, 150)">
    <rect width="210" height="100" class="table-box"/>
    <rect width="210" height="28" class="table-header"/>
    <text x="15" y="19" class="table-title">agendamento_equipamentos</text>

    <text x="15" y="50" class="key-text">PK,FK</text>
    <text x="55" y="50" class="column-name">agendamento_id</text>
    <text x="150" y="50" class="column-type">INTEGER</text>

    <text x="15" y="70" class="key-text">PK,FK</text>
    <text x="55" y="70" class="column-name">equipamento_id</text>
    <text x="150" y="70" class="column-type">INTEGER</text>
  </g>

  <!-- TABELA: equipamentos -->
  <g transform="translate(730, 420)">
    <rect width="210" height="120" class="table-box"/>
    <rect width="210" height="28" class="table-header"/>
    <text x="15" y="19" class="table-title">equipamentos</text>

    <text x="15" y="50" class="key-text">PK</text>
    <text x="45" y="50" class="column-name">id</text>
    <text x="140" y="50" class="column-type">INTEGER</text>

    <text x="45" y="70" class="column-name">nome</text>
    <text x="140" y="70" class="column-type">VARCHAR(100)</text>

    <text x="15" y="90" class="key-text">UQ</text>
    <text x="45" y="90" class="column-name">patrimonio</text>
    <text x="140" y="90" class="column-type">VARCHAR(50)</text>

    <text x="45" y="110" class="column-name">status</text>
    <text x="140" y="110" class="column-type">VARCHAR(20)</text>
  </g>

  <!-- RELACIONAMENTOS / CHAVES ESTRANGEIRAS (Linhas de Ligação) -->
  
  <!-- usuarios.id -> agendamentos.usuario_id -->
  <path d="M 290,150 L 360,150 L 360,300 L 420,300" class="line-fk"/>
  <circle cx="290" cy="150" r="3" class="marker-dot"/>
  <polygon points="415,295 420,300 415,305" fill="#E74C3C"/>

  <!-- salas.id -> agendamentos.sala_id -->
  <path d="M 290,450 L 360,450 L 360,320 L 420,320" class="line-fk"/>
  <circle cx="290" cy="450" r="3" class="marker-dot"/>
  <polygon points="415,315 420,320 415,325" fill="#E74C3C"/>

  <!-- agendamentos.id -> agendamento_equipamentos.agendamento_id -->
  <path d="M 640,260 L 685,260 L 685,190 L 730,190" class="line-fk"/>
  <circle cx="640" cy="260" r="3" class="marker-dot"/>
  <polygon points="725,185 730,190 725,195" fill="#E74C3C"/>

  <!-- equipamentos.id -> agendamento_equipamentos.equipamento_id -->
  <path d="M 835,420 L 835,330 L 835,250" class="line-fk"/>
  <circle cx="835" cy="420" r="3" class="marker-dot"/>
  <polygon points="830,255 835,250 840,255" fill="#E74C3C"/>

</svg>"""
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(svg_content)

def create_class_svg(filepath):
    svg_content = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1000 800" width="100%" height="100%">
  <defs>
    <style>
      .title { font-family: 'Segoe UI', Arial, sans-serif; font-size: 20px; font-weight: bold; fill: #2C3E50; }
      .class-title { font-family: 'Segoe UI', Arial, sans-serif; font-size: 12px; font-weight: bold; fill: #FFFFFF; }
      .item-text { font-family: 'Consolas', 'Courier New', monospace; font-size: 10px; fill: #2C3E50; }
      .class-box { fill: #FCFBFB; stroke: #27AE60; stroke-width: 1.5px; rx: 3px; }
      .class-header { fill: #27AE60; stroke: #27AE60; stroke-width: 1.5px; rx: 3px; }
      .line { stroke: #7F8C8D; stroke-width: 1.5px; fill: none; }
      .arrow { fill: none; stroke: #7F8C8D; stroke-width: 1.5px; }
    </style>
  </defs>

  <rect width="100%" height="100%" fill="#FAFAFA"/>
  
  <text x="50" y="45" class="title">Diagrama de Classes - SisReserva</text>

  <!-- CLASSE: Usuario -->
  <g transform="translate(60, 100)">
    <rect width="200" height="150" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">model.Usuario</text>
    <text x="10" y="45" class="item-text">- id: Integer</text>
    <text x="10" y="58" class="item-text">- nome: String</text>
    <text x="10" y="71" class="item-text">- email: String</text>
    <text x="10" y="84" class="item-text">- perfil: String</text>
    <line x1="0" y1="92" x2="200" y2="92" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="108" class="item-text">+ getters / setters()</text>
    <text x="10" y="121" class="item-text">+ toString(): String</text>
  </g>

  <!-- CLASSE: Sala -->
  <g transform="translate(300, 100)">
    <rect width="200" height="150" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">model.Sala</text>
    <text x="10" y="45" class="item-text">- id: Integer</text>
    <text x="10" y="58" class="item-text">- nome: String</text>
    <text x="10" y="71" class="item-text">- capacidade: int</text>
    <text x="10" y="84" class="item-text">- tipo: String</text>
    <text x="10" y="97" class="item-text">- localizacao: String</text>
    <line x1="0" y1="104" x2="200" y2="104" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="120" class="item-text">+ getters / setters()</text>
    <text x="10" y="133" class="item-text">+ toString(): String</text>
  </g>

  <!-- CLASSE: Equipamento -->
  <g transform="translate(740, 100)">
    <rect width="200" height="150" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">model.Equipamento</text>
    <text x="10" y="45" class="item-text">- id: Integer</text>
    <text x="10" y="58" class="item-text">- nome: String</text>
    <text x="10" y="71" class="item-text">- patrimonio: String</text>
    <text x="10" y="84" class="item-text">- status: String</text>
    <line x1="0" y1="92" x2="200" y2="92" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="108" class="item-text">+ getters / setters()</text>
    <text x="10" y="121" class="item-text">+ toString(): String</text>
  </g>

  <!-- CLASSE: Agendamento -->
  <g transform="translate(520, 100)">
    <rect width="200" height="190" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">model.Agendamento</text>
    <text x="10" y="45" class="item-text">- id: Integer</text>
    <text x="10" y="58" class="item-text">- usuario: Usuario</text>
    <text x="10" y="71" class="item-text">- sala: Sala</text>
    <text x="10" y="84" class="item-text">- dataReserva: String</text>
    <text x="10" y="97" class="item-text">- horaInicio, horaFim: String</text>
    <text x="10" y="110" class="item-text">- status, objetivo: String</text>
    <text x="10" y="123" class="item-text">- equipamentos: List&lt;Eq&gt;</text>
    <line x1="0" y1="130" x2="200" y2="130" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="145" class="item-text">+ addEquipamento(Eq)</text>
    <text x="10" y="158" class="item-text">+ getters / setters()</text>
  </g>

  <!-- CLASSE: ConnectionFactory -->
  <g transform="translate(60, 350)">
    <rect width="200" height="90" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">db.ConnectionFactory</text>
    <text x="10" y="45" class="item-text">- URL: String</text>
    <line x1="0" y1="52" x2="200" y2="52" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="68" class="item-text">+ getConnection(): Connection</text>
    <text x="10" y="81" class="item-text">- initializeDatabase(c)</text>
  </g>

  <!-- CAMADA DAO -->
  <g transform="translate(300, 350)">
    <rect width="200" height="150" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">dao.AgendamentoDAO</text>
    <text x="10" y="45" class="item-text">- sqlQuerys: String</text>
    <line x1="0" y1="52" x2="200" y2="52" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="68" class="item-text">+ inserir(Agendamento)</text>
    <text x="10" y="81" class="item-text">+ atualizar(Agendamento)</text>
    <text x="10" y="94" class="item-text">+ excluir(int)</text>
    <text x="10" y="107" class="item-text">+ buscarPorId(int): Agend</text>
    <text x="10" y="120" class="item-text">+ listarTodos(): List&lt;Agend&gt;</text>
  </g>

  <!-- OUTROS DAOS -->
  <g transform="translate(60, 520)">
    <rect width="200" height="90" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">dao.UsuarioDAO / SalaDAO</text>
    <line x1="0" y1="35" x2="200" y2="35" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="55" class="item-text">+ inserir() / atualizar() / excluir()</text>
    <text x="10" y="75" class="item-text">+ listarTodos() / buscarPorId()</text>
  </g>

  <!-- CAMADA SERVICE -->
  <g transform="translate(520, 350)">
    <rect width="200" height="150" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">service.AgendamentoService</text>
    <text x="10" y="45" class="item-text">- dao: AgendamentoDAO</text>
    <line x1="0" y1="52" x2="200" y2="52" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="68" class="item-text">+ salvar(Agendamento)</text>
    <text x="10" y="81" class="item-text">+ cancelar(int)</text>
    <text x="10" y="94" class="item-text">+ excluir(int)</text>
    <text x="10" y="107" class="item-text">- validarCampos(Agendamento)</text>
    <text x="10" y="120" class="item-text">- verificarConflitoSala()</text>
    <text x="10" y="133" class="item-text">- verificarConflitoEquip()</text>
  </g>

  <!-- INTERFACE GRAFICA -->
  <g transform="translate(740, 350)">
    <rect width="200" height="150" class="class-box"/>
    <rect width="200" height="25" class="class-header"/>
    <text x="100" y="17" text-anchor="middle" class="class-title">ui.MainFrame / Panels</text>
    <text x="10" y="45" class="item-text">- tabbedPane: JTabbedPane</text>
    <text x="10" y="58" class="item-text">- panelAgendamentos: Panel</text>
    <line x1="0" y1="65" x2="200" y2="65" stroke="#27AE60" stroke-width="1"/>
    <text x="10" y="85" class="item-text">+ MainFrame()</text>
    <text x="10" y="100" class="item-text">+ notificarAtualizacaoGeral()</text>
  </g>

  <!-- LINHAS DE RELAÇÃO / ASSOCIAÇÃO -->
  <!-- Agendamento -> Usuario -->
  <path d="M 520,200 L 260,200" class="arrow" marker-start="url(#arrow)"/>
  <!-- Agendamento -> Sala -->
  <path d="M 520,150 L 500,150 L 500,150 Q 500,120 400,120 L 500,120" class="arrow"/>
  <!-- Agendamento -> Equipamento -->
  <path d="M 720,200 L 740,200" class="arrow"/>

  <!-- Service -> DAO -->
  <path d="M 520,425 L 500,425" class="arrow"/>
  <!-- UI -> Service -->
  <path d="M 740,425 L 720,425" class="arrow"/>

</svg>"""
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(svg_content)

if __name__ == "__main__":
    os.makedirs("docs", exist_ok=True)
    create_der_svg(os.path.join("docs", "der.svg"))
    create_logical_svg(os.path.join("docs", "modelo_logico.svg"))
    create_class_svg(os.path.join("docs", "diagrama_classe.svg"))
    print("Diagramas gerados com sucesso na pasta docs/")
