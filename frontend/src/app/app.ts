import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  correo = '';
  ruc = '';
  placa = '';
  codigo = '';
  jsonAmt = '';
  idConsulta = '';
  cedulaAnt = '';
  resultadoAnt: any = null;
  mensajeAnt = '';

  resultadoRuc: any = null;
  resultadoVehiculo: any = null;
  resultadoMatricula: any = null;
  resultadoAmt: any = null;

  mensajeRuc = '';
  mensajeVehiculo = '';
  mensajeMatricula = '';
  mensajeAmt = '';

  constructor(private cdr: ChangeDetectorRef) {}

  private async solicitar(url: string, opciones?: RequestInit) {

    const respuesta = await fetch(url, opciones);
    const texto = await respuesta.text();

    if (!respuesta.ok) {
      throw new Error(`Error ${respuesta.status}: ${texto}`);
    }

    try {
      return JSON.parse(texto);
    } catch {
      return texto;
    }
  }

  async consultarRuc() {

    this.resultadoRuc = null;

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.correo)) {
      this.mensajeRuc = 'Ingrese un correo válido.';
      return;
    }

    if (!/^\d{13}$/.test(this.ruc)) {
      this.mensajeRuc = 'El RUC debe tener 13 dígitos.';
      return;
    }

    this.mensajeRuc = 'Consultando SRI...';

    try {

      this.resultadoRuc = await this.solicitar(
        `/sri/api/contribuyentes/datos/${this.ruc}`
      );

      if (!this.resultadoRuc.existe) {
        this.mensajeRuc = 'El RUC no existe.';
      } else if (!this.resultadoRuc.personaNatural) {
        this.mensajeRuc = 'El RUC no pertenece a una persona natural.';
      } else {
        this.mensajeRuc = 'Contribuyente encontrado.';
      }

    } catch {
      this.mensajeRuc = 'Servicio SRI no disponible.';
    }

    this.cdr.detectChanges();
  }

  async consultarVehiculo() {

    this.resultadoVehiculo = null;
    this.placa = this.placa.trim().toUpperCase();

    if (!this.placa) {
      this.mensajeVehiculo = 'Ingrese una placa.';
      return;
    }

    this.mensajeVehiculo = 'Consultando vehículo...';

    try {

      this.resultadoVehiculo = await this.solicitar(
        `/vehiculos/api/vehiculos/datos/${encodeURIComponent(this.placa)}`
      );

      this.mensajeVehiculo = this.resultadoVehiculo.existe
        ? 'Vehículo encontrado.'
        : 'Vehículo no encontrado.';

    } catch {
      this.mensajeVehiculo = 'Servicio vehicular no disponible.';
    }

    this.cdr.detectChanges();
  }

  async consultarMatricula() {

    this.resultadoMatricula = null;

    if (!this.codigo.trim()) {
      this.mensajeMatricula = 'Ingrese el código del vehículo.';
      return;
    }

    this.mensajeMatricula = 'Consultando matrícula...';

    try {

      this.resultadoMatricula = await this.solicitar(
        `/vehiculos/api/vehiculos/matricula/${encodeURIComponent(this.codigo)}`
      );

      this.mensajeMatricula = 'Consulta realizada.';

    } catch {
      this.mensajeMatricula = 'No fue posible obtener los valores de matrícula.';
    }

    this.cdr.detectChanges();
  }

  async procesarAmt() {

    this.resultadoAmt = null;
    this.idConsulta = '';

    let datos;

    try {

      datos = JSON.parse(this.jsonAmt);

      if (
        String(datos.lsCodError) !== '0' ||
        !datos.lsTotales ||
        !datos.lsEstadoCta
      ) {
        throw new Error();
      }

    } catch {
      this.mensajeAmt = 'Ingrese una respuesta JSON válida.';
      return;
    }

    this.mensajeAmt = 'Guardando información...';

    try {

      this.resultadoAmt = await this.solicitar(
        '/transito/api/amt/procesar',
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(datos)
        }
      );

      this.idConsulta = this.resultadoAmt.idConsulta;

      this.mensajeAmt = 'Información importada y guardada en Upstash.';

    } catch {
      this.mensajeAmt = 'Error al almacenar la información.';
    }

    this.cdr.detectChanges();
  }

  async consultarCache() {

    if (!this.idConsulta.trim()) {
      this.mensajeAmt = 'Ingrese el identificador de consulta.';
      return;
    }

    this.resultadoAmt = null;
    this.mensajeAmt = 'Consultando Upstash...';

    try {

      this.resultadoAmt = await this.solicitar(
        `/transito/api/amt/consulta/${encodeURIComponent(this.idConsulta)}`
      );

      this.mensajeAmt = 'Información recuperada desde CACHE.';

    } catch {
      this.mensajeAmt = 'Información no disponible en caché.';
    }

    this.cdr.detectChanges();
  }

  cargarEjemplo() {

    this.jsonAmt = JSON.stringify({
      lsCodError: '0',
      lsTotales: {
        PENDIENTES: { cantidad: '2' },
        PAGADAS: { cantidad: '1' },
        ANULADAS: { cantidad: '0' }
      },
      lsEstadoCta: {
        TOTAL: { valor: '150.00' }
      }
    }, null, 2);

    this.mensajeAmt = 'Datos ficticios cargados para demostración.';
  }
  async consultarAnt() {

    this.resultadoAnt = null;

    if (!/^\d{10}$/.test(this.cedulaAnt)) {
      this.mensajeAnt = 'La cédula debe tener 10 dígitos.';
      return;
    }

    this.mensajeAnt = 'Consultando ANT...';

    try {

      this.resultadoAnt = await this.solicitar(
        `/transito/api/licencias/consulta/${this.cedulaAnt}`
      );

      this.mensajeAnt = 'Respuesta recibida de ANT.';

    } catch {

      this.mensajeAnt =
        'El servicio externo de la ANT no se encuentra disponible. Intente más tarde.';

    }

    this.cdr.detectChanges();
  }
}
