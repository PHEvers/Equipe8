import { Component } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { environment } from './environment';

@Component({
  selector: 'app-root',
  template: `
    <main>
      <p class="project">Radar de Iniciativas · Equipe 8</p>
      <h1>Hello, world!</h1>
      <p>Ambiente <strong>{{ environmentName }}</strong></p>
    </main>
  `,
})
class App {
  readonly environmentName = environment.name;
}

bootstrapApplication(App).catch(error => console.error(error));
