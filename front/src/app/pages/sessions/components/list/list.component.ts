import { Component, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SessionInformation } from '../../../../core/models/sessionInformation.interface';
import { SessionService } from '../../../../core/service/session.service';
import { Session } from '../../../../core/models/session.interface';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { MaterialModule } from '../../../../shared/material.module';

@Component({
  selector: 'app-list',
  imports: [CommonModule, MaterialModule, RouterModule],
  templateUrl: './list.component.html',
  styleUrls: ['./list.component.scss']
})
export class ListComponent {

  private readonly sessionApiService = inject(SessionApiService);
  private readonly sessionService = inject(SessionService);

  public readonly sessions$: Observable<Session[]> =
    this.sessionApiService.all();

  public get user(): SessionInformation | undefined {
    return this.sessionService.sessionInformation;
  }
}
