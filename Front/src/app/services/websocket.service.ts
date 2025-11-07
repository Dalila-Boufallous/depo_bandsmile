import { Injectable } from '@angular/core';
import * as Stomp from '@stomp/stompjs';
import * as SockJS from 'sockjs-client';
import { Subject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class WebSocketService {
  private stompClient: any;
  private notificationSubject = new Subject<any>();
  public notifications$ = this.notificationSubject.asObservable();

  connect() {
    const socket = new SockJS('http://localhost:8081/ws');
    this.stompClient = Stomp.Stomp.over(socket);

    this.stompClient.connect({}, () => {
      this.stompClient.subscribe('/topic/confirmation', (msg: any) => {
        if (msg.body) {
          this.notificationSubject.next(JSON.parse(msg.body));
        }
      });
    });
  }
}
