import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { CONFIG } from '../config';
import { lista } from '../models/lectura';
import {
  aConvenio, aDetalle, aEstado, aPagina, Convenio, Estado, Filtros, Pagina,
  Solicitud, SolicitudDetalle, SolicitudEntrada,
} from '../models/solicitud.model';

/** Única puerta hacia la API. Todo lo que entra pasa por los modelos. */
@Injectable({ providedIn: 'root' })
export class SolicitudService {
  private http = inject(HttpClient);
  private url = `${CONFIG.apiUrl}/v1/solicitudes`;

  convenios(): Observable<Convenio[]> {
    return this.http.get<unknown>(`${CONFIG.apiUrl}/v1/convenios`).pipe(
      map(r => lista(r).map(aConvenio).filter((c): c is Convenio => c !== null)),
    );
  }

  estados(): Observable<Estado[]> {
    return this.http.get<unknown>(`${CONFIG.apiUrl}/v1/estados`).pipe(
      map(r => lista(r).map(aEstado).filter((e): e is Estado => e !== null)),
    );
  }

  consultar(filtros: Filtros, pagina: number, tamanio: number): Observable<Pagina<Solicitud>> {
    let params = new HttpParams().set('page', pagina).set('size', tamanio);
    for (const [clave, valor] of Object.entries(filtros)) {
      if (valor) params = params.set(clave, valor);
    }
    return this.http.get<unknown>(this.url, { params }).pipe(map(aPagina));
  }

  detalle(id: number): Observable<SolicitudDetalle> {
    return this.http.get<unknown>(`${this.url}/${id}`).pipe(
      map(r => {
        const detalle = aDetalle(r);
        if (!detalle) throw new Error('Respuesta no válida');
        return detalle;
      }),
    );
  }

  crear(entrada: SolicitudEntrada) {
    return this.http.post(this.url, entrada);
  }

  editar(id: number, entrada: SolicitudEntrada) {
    return this.http.put(`${this.url}/${id}`, entrada);
  }

  anular(id: number, motivo: string) {
    return this.http.patch(`${this.url}/${id}/anulacion`, { motivo });
  }

  descargar(id: number) {
    return this.http.get(`${this.url}/${id}/descarga`, { responseType: 'blob' });
  }

  generar(id: number) {
    return this.http.post(`${this.url}/${id}/generacion`, {});
  }
}
