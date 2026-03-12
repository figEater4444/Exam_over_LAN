import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

class StudentExamScreen extends StatefulWidget {
  final String proctorIP; // e.g., "192.168.1.50:8080" passed from a QR scanner

  StudentExamScreen({required this.proctorIP});

  @override
  _StudentExamScreenState createState() => _StudentExamScreenState();
}

class _StudentExamScreenState extends State<StudentExamScreen> {
  List<dynamic> _questions = [];
  bool _isLoading = true;

  @override
  void initState() {
    super.initState();
    _fetchExam();
  }

  Future<void> _fetchExam() async {
    try {
      // Connect to the Proctor's local WiFi IP
      final url = Uri.parse('http://${widget.proctorIP}/api/exam');
      final response = await http.get(url);

      if (response.statusCode == 200) {
        setState(() {
          _questions = jsonDecode(response.body);
          _isLoading = false;
        });
      }
    } catch (e) {
      print("Error connecting to Proctor: $e");
      // Handle connection error (e.g., student isn't on the same WiFi)
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Live Exam")),
      body: _isLoading 
        ? Center(child: CircularProgressIndicator())
        : ListView.builder(
            itemCount: _questions.length,
            itemBuilder: (context, index) {
              final q = _questions[index];
              return ListTile(
                title: Text(q['text']),
                subtitle: Text("Options: ${q['options'].values.join(', ')}"),
              );
            },
          ),
    );
  }
}
