import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Usuario } from '../../core/models';
import { PERFIL_ROTULO, iniciais } from '../../shared/constants';

@Component({
  imports: [FormsModule, MatIconModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login implements OnInit {
  private readonly api = inject(ApiService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  senha = '';
  nome = '';
  setor = '';
  readonly modoCadastro = signal(false);
  readonly carregando = signal(false);
  readonly erro = signal('');
  readonly usuariosDemo = signal<Usuario[]>([]);
  readonly perfilRotulo = PERFIL_ROTULO;
  readonly iniciais = iniciais;
  readonly anoAtual = new Date().getFullYear();

  ngOnInit(): void {
    const usuario = this.authService.usuario();
    if (usuario) {
      this.router.navigate([this.destino(usuario)]);
      return;
    }
    this.api.listarUsuarios().subscribe({
      next: (usuarios) => this.usuariosDemo.set(usuarios),
      error: () => undefined,
    });
  }

  enviar(): void {
    if (this.modoCadastro()) {
      this.criarConta();
      return;
    }
    this.entrar();
  }

  alternarModo(): void {
    this.modoCadastro.update((valor) => !valor);
    this.erro.set('');
  }

  criarConta(): void {
    this.erro.set('');

    if (!this.nome.trim() || !this.email.trim() || !this.setor.trim()) {
      this.erro.set('Preencha nome, e-mail e setor para criar a conta.');
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.erro.set('Informe um e-mail válido.');
      return;
    }

    this.carregando.set(true);
    this.api
      .registrar({
        nome: this.nome.trim(),
        email: this.email.trim(),
        setor: this.setor.trim(),
      })
      .subscribe({
        next: (usuario) => {
          this.authService.login(usuario);
          this.router.navigate(['/meus-chamados']);
        },
        error: (erro) => {
          this.carregando.set(false);
          this.erro.set(this.mensagemDeErro(erro, 'Não foi possível criar a conta.'));
        },
      });
  }

  entrar(): void {
    this.erro.set('');

    if (!this.email.trim()) {
      this.erro.set('Informe o e-mail institucional para continuar.');
      return;
    }

    this.carregando.set(true);
    this.api.login(this.email.trim()).subscribe({
      next: (usuario) => {
        this.authService.login(usuario);
        this.router.navigate([this.destino(usuario)]);
      },
      error: () => {
        this.carregando.set(false);
        this.erro.set('E-mail não encontrado ou usuário inativo. Verifique os dados e tente novamente.');
      },
    });
  }

  usarConta(usuario: Usuario): void {
    this.email = usuario.email;
    this.senha = 'demo';
    this.entrar();
  }

  private mensagemDeErro(erro: unknown, padrao: string): string {
    const corpo = (erro as { error?: { mensagem?: string } })?.error;
    return corpo?.mensagem ?? padrao;
  }

  private destino(usuario: Usuario): string {
    if (usuario.perfil === 'SOLICITANTE') {
      return '/meus-chamados';
    }
    if (usuario.perfil === 'TECNICO') {
      return '/chamados';
    }
    return '/dashboard';
  }
}
