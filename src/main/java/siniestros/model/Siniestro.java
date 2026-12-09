package siniestros.model;

public class Siniestro {
	private String numeroPoliza;
	private String descripcion;
	private String fecha;
	private String estado;
	
	public Siniestro() {
		
	}
	
	public Siniestro(String numeroPoliza, String descripcion, String fecha, String estado) {
		this.numeroPoliza=numeroPoliza;
		this.descripcion=descripcion;
		this.fecha=fecha;
		this.estado=estado;
	}

	public String getNumeroPoliza() {
		return numeroPoliza;
	}

	public void setNumeroPoliza(String numeroPoliza) {
		this.numeroPoliza = numeroPoliza;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
