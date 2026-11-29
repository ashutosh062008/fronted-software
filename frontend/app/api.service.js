// api.service.js
angular.module('pmpApp')
.service('ApiService', ['$http', function($http) {
  var BASE = window.PMP_API_URL
    || ((window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1')
        ? 'http://localhost:8080'
        : 'https://pmp-backend-lcaz.onrender.com');

  // --- AUTH ---
  this.login = function(d) {
    return $http.post(BASE + '/api/auth/login', d);
  };
  this.regStudent = function(d) {
    return $http.post(BASE + '/api/auth/register/student', d);
  };
  this.regCompany = function(d) {
    return $http.post(BASE + '/api/auth/register/company', d);
  };

  // --- STUDENT ---
  this.getStudentProfile = function() {
    return $http.get(BASE + '/api/student/profile');
  };
  this.updateStudentProfile = function(d) {
    return $http.put(BASE + '/api/student/profile', d);
  };
  this.uploadResume = function(file) {
    var formData = new FormData();
    formData.append('file', file);
    return $http.post(BASE + '/api/student/profile/resume', formData, {
      transformRequest: angular.identity,
      headers: { 'Content-Type': undefined }
    });
  };
  this.getStudentDrives = function() {
    return $http.get(BASE + '/api/student/drives');
  };
  this.applyToDrive = function(driveId) {
    return $http.post(BASE + '/api/student/drives/' + driveId + '/apply');
  };
  this.getMyApplications = function() {
    return $http.get(BASE + '/api/student/applications');
  };
  this.withdrawApplication = function(id) {
    return $http.put(BASE + '/api/student/applications/' + id + '/withdraw');
  };
  this.getMySelections = function() {
    return $http.get(BASE + '/api/student/selections');
  };
  this.respondToOffer = function(selectionId, response) {
    return $http.put(BASE + '/api/student/selections/' + selectionId + '/offer-response', { response: response });
  };

  // --- COMPANY ---
  this.getCompanyProfile = function() {
    return $http.get(BASE + '/api/company/profile');
  };
  this.getCompanyDrives = function() {
    return $http.get(BASE + '/api/company/drives');
  };
  this.postDrive = function(d) {
    return $http.post(BASE + '/api/company/drives', d);
  };
  this.getDriveApplicants = function(driveId, params) {
    return $http.get(BASE + '/api/company/drives/' + driveId + '/applicants', { params: params });
  };
  this.updateApplicantStatus = function(appId, data) {
    return $http.put(BASE + '/api/company/applications/' + appId + '/status', data);
  };
  this.recordRoundResult = function(appId, data) {
    return $http.post(BASE + '/api/company/applications/' + appId + '/round-results', data);
  };
  this.submitFinalList = function(driveId) {
    return $http.post(BASE + '/api/company/drives/' + driveId + '/submit-final-list', {});
  };
  this.exportApplicantsCsvUrl = function(driveId) {
    return BASE + '/api/company/drives/' + driveId + '/applicants/export';
  };

  // --- ADMIN (TPO) ---
  this.getPendingStudents = function() {
    return $http.get(BASE + '/api/admin/students/pending');
  };
  this.verifyStudent = function(id) {
    return $http.put(BASE + '/api/admin/students/' + id + '/verify');
  };
  this.rejectStudent = function(id, reason) {
    return $http.put(BASE + '/api/admin/students/' + id + '/reject', null, { params: { reason: reason } });
  };
  this.getPendingCompanies = function() {
    return $http.get(BASE + '/api/admin/companies/pending');
  };
  this.approveCompany = function(id) {
    return $http.put(BASE + '/api/admin/companies/' + id + '/approve');
  };
  this.rejectCompany = function(id, reason) {
    return $http.put(BASE + '/api/admin/companies/' + id + '/reject', null, { params: { reason: reason } });
  };
  this.getPendingDrives = function() {
    return $http.get(BASE + '/api/admin/drives/pending');
  };
  this.approveDrive = function(id, allowClash) {
    return $http.put(BASE + '/api/admin/drives/' + id + '/approve', null, { params: { allowClash: allowClash || false } });
  };
  this.rejectDrive = function(id, reason) {
    return $http.put(BASE + '/api/admin/drives/' + id + '/reject', null, { params: { reason: reason } });
  };
  this.returnDrive = function(id, comments) {
    return $http.put(BASE + '/api/admin/drives/' + id + '/return', { comments: comments });
  };
  this.confirmSelections = function(driveId) {
    return $http.post(BASE + '/api/admin/drives/' + driveId + '/confirm-selections', {});
  };
  this.getPlacementReport = function() {
    return $http.get(BASE + '/api/admin/reports');
  };
  this.exportPlacementReportUrl = function() {
    return BASE + '/api/admin/reports/export';
  };
  this.getAuditLogs = function() {
    return $http.get(BASE + '/api/admin/audit-logs');
  };
  this.getAllApplications = function() {
    return $http.get(BASE + '/api/admin/applications');
  };
  this.createAnnouncement = function(d) {
    return $http.post(BASE + '/api/admin/announcements', d);
  };

  // --- NOTIFICATIONS & ANNOUNCEMENTS ---
  this.getNotifications = function() {
    return $http.get(BASE + '/api/notifications');
  };
  this.getUnreadCount = function() {
    return $http.get(BASE + '/api/notifications/unread-count');
  };
  this.markNotificationRead = function(id) {
    return $http.put(BASE + '/api/notifications/' + id + '/read');
  };
  this.getAnnouncements = function() {
    return $http.get(BASE + '/api/announcements');
  };

  // --- FILE DOWNLOAD ---
  this.getResumeUrl = function(path) {
    return BASE + '/api/files/resumes?path=' + encodeURIComponent(path);
  };
}]);
