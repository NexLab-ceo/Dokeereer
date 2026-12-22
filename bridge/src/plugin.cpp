#define WIN32_LEAN_AND_MEAN
#include <winsock2.h>
#include <windows.h>
#include <ws2tcpip.h>
#include <cstring>
#include <cstdio>
#include "XPLMPlugin.h"
#include "XPLMDataAccess.h"
#include "XPLMProcessing.h"
#include "flightdeck_protocol.h"
#pragma comment(lib, "Ws2_32.lib")
namespace {
SOCKET sockfd = INVALID_SOCKET;
XPLMDataRef ias=nullptr, alt=nullptr, hdg=nullptr, pitch=nullptr, roll=nullptr, vsi=nullptr;
sockaddr_in destination{};
float flightLoop(float, float, int, void*) {
 if(sockfd==INVALID_SOCKET) return 1.0f;
 char msg[768];
 const double a=ias?XPLMGetDataf(ias)*1.943844:0.0;
 const double h=alt?XPLMGetDataf(alt)*3.28084:0.0;
 const double d=hdg?XPLMGetDataf(hdg):0.0;
 const double p=pitch?XPLMGetDataf(pitch):0.0;
 const double r=roll?XPLMGetDataf(roll):0.0;
 const double v=vsi?XPLMGetDataf(vsi):0.0;
 std::snprintf(msg,sizeof(msg),"{\"v\":1,\"type\":\"telemetry\",\"data\":{\"ias_kt\":%.1f,\"altitude_ft\":%.1f,\"heading_deg\":%.1f,\"pitch_deg\":%.1f,\"roll_deg\":%.1f,\"vertical_speed_fpm\":%.1f}}",a,h,d,p,r,v);
 sendto(sockfd,msg,(int)std::strlen(msg),0,(sockaddr*)&destination,sizeof(destination));
 return 0.1f;
}
}
PLUGIN_API int XPluginStart(char* name,char* sig,char* desc) {
 std::strcpy(name,"FlightDeck Bridge"); std::strcpy(sig,"cc.yevqo.flightdeck.bridge"); std::strcpy(desc,"Generic X-Plane telemetry bridge for FlightDeck.");
 WSADATA w{}; if(WSAStartup(MAKEWORD(2,2),&w)!=0) return 0;
 sockfd=socket(AF_INET,SOCK_DGRAM,IPPROTO_UDP); if(sockfd==INVALID_SOCKET) return 0;
 BOOL yes=TRUE; setsockopt(sockfd,SOL_SOCKET,SO_BROADCAST,(const char*)&yes,sizeof(yes));
 destination.sin_family=AF_INET;
 destination.sin_port=htons(flightdeck::kTelemetryPort);
#ifndef FLIGHTDECK_TABLET_IP
#define FLIGHTDECK_TABLET_IP "255.255.255.255"
#endif
 if(inet_pton(AF_INET, FLIGHTDECK_TABLET_IP, &destination.sin_addr)!=1) {
   closesocket(sockfd); sockfd=INVALID_SOCKET; WSACleanup(); return 0;
 }
 ias=XPLMFindDataRef("sim/flightmodel/position/indicated_airspeed");
 alt=XPLMFindDataRef("sim/flightmodel/position/elevation");
 hdg=XPLMFindDataRef("sim/flightmodel/position/psi");
 pitch=XPLMFindDataRef("sim/flightmodel/position/theta");
 roll=XPLMFindDataRef("sim/flightmodel/position/phi");
 vsi=XPLMFindDataRef("sim/flightmodel/position/vh_ind_fpm");
 XPLMRegisterFlightLoopCallback(flightLoop,-1.0f,nullptr); return 1;
}
PLUGIN_API void XPluginStop(void) { XPLMUnregisterFlightLoopCallback(flightLoop,nullptr); if(sockfd!=INVALID_SOCKET) closesocket(sockfd); sockfd=INVALID_SOCKET; WSACleanup(); }
PLUGIN_API int XPluginEnable(void) { return 1; }
PLUGIN_API void XPluginDisable(void) {}
PLUGIN_API void XPluginReceiveMessage(XPLMPluginID,int,void*) {}
