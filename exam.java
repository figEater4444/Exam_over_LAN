import 'dart:io';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:network_info_plus/network_info_plus.dart';

class ProctorServerScreen extends StatefulWidget {
  @override
  _ProctorServerScreenState createState() => _ProctorServerScreenState();
}

class _ProctorServerScreenState extends State<ProctorServerScreen> {
  String _serverIP = "Starting server...";
  HttpServer? _server;

  @override
  void initState() {
    super.initState();
    _startLocalServer();
  }

  Future<void> _startLocalServer() async {
    // 1. Get the Proctor phone's WiFi IP Address
    final info = NetworkInfo();
    final wifiIP = await info.getWifiIP(); 

    if (wifiIP != null) {
      // 2. Bind the server to the WiFi network on port 8080
      _server = await HttpServer.bind(InternetAddress.anyIPv4, 8080);
      
      setState(() {
        _serverIP = "$wifiIP:8080";
      });

      // 3. Listen for incoming Student connections
      await for (HttpRequest request in _server!) {
        // Handle the API request for the exam questions
        if (request.uri.path == '/api/exam') {
          _sendExamData(request);
        } else {
          request.response
            ..statusCode = HttpStatus.notFound
            ..write('Endpoint not found')
            ..close();
        }
      }
    } else {
      setState(() {
        _serverIP = "Please connect to School WiFi.";
      });
    }
  }

  void _sendExamData(HttpRequest request) {
    // The test data format we created earlier
    List<Map<String, dynamic>> examQuestions = [
      {"text": "What is 2 + 2?", "options": {"A": "3", "B": "4", "C": "5"}, "correct": "B"},
      {"text": "Capital of India?", "options": {"A": "Mumbai", "B": "Delhi", "C": "Goa"}, "correct": "B"}
    ];

    request.response
      ..headers.contentType = ContentType.json
      ..headers.add('Access-Control-Allow-Origin', '*') // Allow cross-origin if needed
      ..write(jsonEncode(examQuestions))
      ..close();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Proctor Dashboard")),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text("Ask students to connect to:", style: TextStyle(fontSize: 18)),
            SizedBox(height: 10),
            // Display this IP so students can enter it, or turn it into a QR code
            Text(_serverIP, style: TextStyle(fontSize: 32, fontWeight: FontWeight.bold)),
          ],
        ),
      ),
    );
  }
}
