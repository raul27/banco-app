# Banco Frontend

Frontend del sistema bancario construido con **Angular 21**, **TypeScript**, **CSS plano** y **Jest** para pruebas unitarias.

La aplicacion permite gestionar:

- clientes;
- cuentas;
- movimientos;
- reportes.

## Pruebas unitarias

Este proyecto usa **Jest** como framework de pruebas unitarias, junto con:

- `jest-preset-angular` para integrar Jest con Angular;
- `jsdom` para simular el DOM;
- `TestBed` de Angular para montar componentes y servicios en pruebas.

### Como ejecutar las pruebas

Desde la carpeta `banco-frontend`:

```bash
npm test
```

En PowerShell, si la ejecucion de scripts esta restringida, puede usarse:

```bash
npm.cmd test
```

### Modo observacion

Para ejecutar las pruebas y dejarlas observando cambios:

```bash
npm run test:watch
```

### Cobertura

Si se desea generar cobertura:

```bash
npx jest --coverage
```

