// admin.ctrl.js
angular.module('pmpApp')

// Admin Overview Controller
.controller('AdminDashCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.report = null;
  $scope.pendingStudents = [];
  $scope.pendingCompanies = [];
  $scope.pendingDrives = [];
  $scope.auditLogs = [];
  $scope.loading = true;

  $scope.init = function() {
    $scope.loading = true;
    ApiService.getPlacementReport().then(function(res) {
      $scope.report = res.data.data;
    }).catch(angular.noop);

    ApiService.getPendingStudents().then(function(res) {
      $scope.pendingStudents = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getPendingCompanies().then(function(res) {
      $scope.pendingCompanies = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getPendingDrives().then(function(res) {
      $scope.pendingDrives = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getAuditLogs().then(function(res) {
      $scope.auditLogs = (res.data.data || []).slice(0, 6);
    }).catch(angular.noop).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.init();
}])

// Admin Approvals Inbox Controller (Students, Companies, Drives)
.controller('AdminApprovalsCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.tab = 'students';
  $scope.pendingStudents = [];
  $scope.pendingCompanies = [];
  $scope.pendingDrives = [];
  $scope.loading = true;

  // Custom Action Modal (replaces browser prompt/confirm)
  $scope.actionModal = {
    show: false,
    title: '',
    description: '',
    label: '',
    actionType: '',
    target: null,
    reason: '',
    btnClass: 'btn-danger',
    btnText: 'Confirm'
  };

  $scope.loadData = function() {
    $scope.loading = true;
    ApiService.getPendingStudents().then(function(res) {
      $scope.pendingStudents = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getPendingCompanies().then(function(res) {
      $scope.pendingCompanies = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getPendingDrives().then(function(res) {
      $scope.pendingDrives = res.data.data || [];
    }).catch(angular.noop).finally(function() {
      $scope.loading = false;
    });
  };

  // Student verification
  $scope.verifyStudent = function(s) {
    ApiService.verifyStudent(s.studentId || s.id).then(function() {
      ToastService.success('Student verified: ' + (s.name || s.email));
      $scope.loadData();
    }).catch(function(err) {
      ToastService.error((err.data && err.data.message) || 'Verification failed.');
    });
  };

  $scope.openRejectStudentModal = function(s) {
    $scope.actionModal = {
      show: true,
      title: 'Reject Student Registration',
      description: 'You are about to reject the registration of ' + (s.name || s.email) + ' (Roll: ' + (s.rollNo || s.rollNumber) + ').',
      label: 'Reason for rejection *',
      actionType: 'REJECT_STUDENT',
      target: s,
      reason: 'Incomplete academic documentation or invalid roll number.',
      btnClass: 'btn-danger',
      btnText: 'Reject Student'
    };
  };

  // Company approvals
  $scope.approveCompany = function(c) {
    ApiService.approveCompany(c.companyId || c.id).then(function() {
      ToastService.success('Company approved: ' + c.companyName);
      $scope.loadData();
    }).catch(function(err) {
      ToastService.error((err.data && err.data.message) || 'Approval failed.');
    });
  };

  $scope.openRejectCompanyModal = function(c) {
    $scope.actionModal = {
      show: true,
      title: 'Reject Company Registration',
      description: 'You are about to reject the registration of ' + c.companyName + '.',
      label: 'Reason for rejection *',
      actionType: 'REJECT_COMPANY',
      target: c,
      reason: 'Company credentials could not be verified with campus TPO policy.',
      btnClass: 'btn-danger',
      btnText: 'Reject Company'
    };
  };

  // Drive actions
  $scope.approveDrive = function(d) {
    ApiService.approveDrive(d.driveId || d.id, false).then(function() {
      ToastService.success('Drive approved and broadcasted to students: ' + d.jobRole);
      $scope.loadData();
    }).catch(function(err) {
      ToastService.error((err.data && err.data.message) || 'Drive approval failed.');
    });
  };

  $scope.openRejectDriveModal = function(d) {
    $scope.actionModal = {
      show: true,
      title: 'Reject Placement Drive',
      description: 'You are about to reject the drive: ' + d.jobRole + ' from ' + (d.companyName || 'Recruiter') + '.',
      label: 'Reason for rejection *',
      actionType: 'REJECT_DRIVE',
      target: d,
      reason: 'Compensation or role criteria does not meet institution guidelines.',
      btnClass: 'btn-danger',
      btnText: 'Reject Drive'
    };
  };

  $scope.openReturnDriveModal = function(d) {
    $scope.actionModal = {
      show: true,
      title: 'Return Drive with Comments',
      description: 'Return this drive to ' + (d.companyName || 'Recruiter') + ' for corrections.',
      label: 'Comments for corrections *',
      actionType: 'RETURN_DRIVE',
      target: d,
      reason: 'Please adjust minimum CGPA to 7.0 and update the deadline.',
      btnClass: 'btn-warning',
      btnText: 'Return Drive'
    };
  };

  $scope.executeModalAction = function() {
    var act = $scope.actionModal.actionType;
    var target = $scope.actionModal.target;
    var reason = ($scope.actionModal.reason || '').trim();

    if (!reason) {
      ToastService.warning('Please provide a reason or comments.');
      return;
    }

    if (act === 'REJECT_STUDENT') {
      ApiService.rejectStudent(target.studentId || target.id, reason).then(function() {
        ToastService.warning('Student registration rejected.');
        $scope.actionModal.show = false;
        $scope.loadData();
      }).catch(function(err) {
        ToastService.error((err.data && err.data.message) || 'Action failed.');
      });
    } else if (act === 'REJECT_COMPANY') {
      ApiService.rejectCompany(target.companyId || target.id, reason).then(function() {
        ToastService.warning('Company registration rejected.');
        $scope.actionModal.show = false;
        $scope.loadData();
      }).catch(function(err) {
        ToastService.error((err.data && err.data.message) || 'Action failed.');
      });
    } else if (act === 'REJECT_DRIVE') {
      ApiService.rejectDrive(target.driveId || target.id, reason).then(function() {
        ToastService.warning('Placement drive rejected.');
        $scope.actionModal.show = false;
        $scope.loadData();
      }).catch(function(err) {
        ToastService.error((err.data && err.data.message) || 'Action failed.');
      });
    } else if (act === 'RETURN_DRIVE') {
      ApiService.returnDrive(target.driveId || target.id, reason).then(function() {
        ToastService.info('Placement drive returned with comments.');
        $scope.actionModal.show = false;
        $scope.loadData();
      }).catch(function(err) {
        ToastService.error((err.data && err.data.message) || 'Action failed.');
      });
    }
  };

  $scope.loadData();
}])

// Admin Reports & Analytics Controller
.controller('AdminReportsCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.report = null;
  $scope.loading = true;

  $scope.loadReport = function() {
    $scope.loading = true;
    ApiService.getPlacementReport().then(function(res) {
      $scope.report = res.data.data;
    }).catch(function() {
      ToastService.error('Failed to load placement report.');
    }).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.getExportUrl = function() {
    return ApiService.exportPlacementReportUrl();
  };

  $scope.loadReport();
}])

// Admin Campus Announcements Controller
.controller('AdminAnnouncementsCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.announcements = [];
  $scope.newNotice = { title: '', content: '' };
  $scope.loading = true;
  $scope.publishing = false;

  $scope.loadAnnouncements = function() {
    $scope.loading = true;
    ApiService.getAnnouncements().then(function(res) {
      $scope.announcements = res.data.data || [];
    }).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.publishNotice = function() {
    var title = ($scope.newNotice.title || '').trim();
    var content = ($scope.newNotice.content || '').trim();

    if (!title || !content) {
      ToastService.warning('Please provide both headline and content for the notice.');
      return;
    }

    $scope.publishing = true;
    ApiService.createAnnouncement({ title: title, message: content }).then(function() {
      ToastService.success('Announcement broadcasted across campus!');
      $scope.newNotice = { title: '', content: '' };
      $scope.loadAnnouncements();
    }).catch(function(err) {
      ToastService.error((err.data && err.data.message) || 'Broadcast failed.');
    }).finally(function() {
      $scope.publishing = false;
    });
  };

  $scope.loadAnnouncements();
}]);
