package pe.golazo.reservas.pattern.decorator;

/** Decorador abstracto: envuelve otra calculadora y le agrega comportamiento. */
public abstract class TarifaDecorator implements CalculadoraTarifa {
    protected final CalculadoraTarifa envuelta;
    protected TarifaDecorator(CalculadoraTarifa envuelta) { this.envuelta = envuelta; }
}
