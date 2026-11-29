// company.ctrl.js
angular.module('pmpApp')

// Company Dashboard Controller
.controller('CompanyDashCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.profile = null;
  $scope.drives = [];
  $scope.loading = true;

  $scope.init = function() {
    $scope.loading = true;
    ApiService.getCompanyProfile().then(function(res) {
      $scope.profile = res.data.data;
    }).catch(function() {
      ToastService.error('Failed to load company profile.');
    }).finally(function() {
      $scope.loading = false;
    });

    ApiService.getCompanyDrives().then(function(res) {
      $scope.drives = res.data.data || [];
    }).catch(angular.noop);
  };

  $scope.init();
}])

// Company Drives Controller
.controller('CompanyDrivesCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.drives = [];
  $scope.loading = true;
  $scope.showModal = false;

  function initForm() {
    var today = new Date();
    var nextWeek = new Date(today.getTime() + 7 * 24 * 60 * 60 * 1000);
    var driveDate = new Date(today.getTime() + 14 * 24 * 60 * 60 * 1000);

    $scope.newDrive = {
      jobRole: '',
      packageRange: '10-14 LPA',
      location: 'Bangalore / Hybrid',
      driveDateStr: driveDate.toISOString().split('T')[0],
      deadlineStr: nextWeek.toISOString().split('T')[0] + 'T23:59:00',
      eligibilityCriteria: {
        allowedBranches: 'CSE,ECE,IT',
        minCgpa: 7.0,
        maxBacklogs: 0,
        gradYear: 2026
      },
      rounds: [
        { roundNo: 1, roundName: 'Online Coding Assessment' },
        { roundNo: 2, roundName: 'Technical & HR Interview' }
      ]
    };
  }
  initForm();

  $scope.loadDrives = function() {
    $scope.loading = true;
    ApiService.getCompanyDrives().then(function(res) {
      $scope.drives = res.data.data || [];
    }).catch(function() {
      ToastService.error('Failed to load drives.');
    }).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.addRound = function() {
    $scope.newDrive.rounds.push({
      roundNo: $scope.newDrive.rounds.length + 1,
      roundName: 'Round ' + ($scope.newDrive.rounds.length + 1)
    });
  };

  $scope.removeRound = function(idx) {
    $scope.newDrive.rounds.splice(idx, 1);
    for (var i = 0; i < $scope.newDrive.rounds.length; i++) {
      $scope.newDrive.rounds[i].roundNo = i + 1;
    }
  };

  $scope.postDrive = function() {
    var payload = {
      jobRole: ($scope.newDrive.jobRole || '').trim(),
      packageRange: ($scope.newDrive.packageRange || '').trim(),
      location: ($scope.newDrive.location || '').trim(),
      driveDate: $scope.newDrive.driveDateStr,
      deadline: $scope.newDrive.deadlineStr,
      eligibilityCriteria: {
        allowedBranches: ($scope.newDrive.eligibilityCriteria.allowedBranches || '').trim(),
        minCgpa: parseFloat($scope.newDrive.eligibilityCriteria.minCgpa),
        maxBacklogs: parseInt($scope.newDrive.eligibilityCriteria.maxBacklogs, 10),
        gradYear: parseInt($scope.newDrive.eligibilityCriteria.gradYear, 10)
      },
      rounds: $scope.newDrive.rounds.map(function(r) {
        return { roundNo: parseInt(r.roundNo, 10), roundName: (r.roundName || '').trim() };
      })
    };

    if (!payload.jobRole) {
      ToastService.warning('Job role is required.');
      return;
    }

    ApiService.postDrive(payload)
      .then(function() {
        ToastService.success('Drive created and submitted for TPO approval!');
        $scope.showModal = false;
        initForm();
        $scope.loadDrives();
      })
      .catch(function(err) {
        var msg = (err.data && (err.data.message || err.data.error)) || 'Failed to post drive.';
        ToastService.error(msg);
      });
  };

  $scope.loadDrives();
}])

// Company ATS Controller (Applicant Tracking System)
.controller('CompanyAppsCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.drives = [];
  $scope.selectedDrive = null;
  $scope.applicants = [];
  $scope.loading = true;

  // Filter params
  $scope.filterParams = {
    keyword: '',
    branch: '',
    minCgpa: '',
    status: ''
  };

  // Modals state
  $scope.roundModal = {
    show: false,
    applicant: null,
    roundNo: 1,
    outcome: 'PASSED',
    remarks: ''
  };

  $scope.confirmModal = {
    show: false,
    title: '',
    message: '',
    onConfirm: null
  };

  $scope.loadDrives = function() {
    $scope.loading = true;
    ApiService.getCompanyDrives().then(function(res) {
      $scope.drives = res.data.data || [];
      if ($scope.drives.length > 0) {
        $scope.selectedDrive = $scope.drives[0];
        $scope.loadApplicants();
      }
    }).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.loadApplicants = function() {
    if (!$scope.selectedDrive) return;
    var params = {};
    if ($scope.filterParams.keyword) params.keyword = $scope.filterParams.keyword.trim();
    if ($scope.filterParams.branch)  params.branch = $scope.filterParams.branch;
    if ($scope.filterParams.minCgpa) params.minCgpa = parseFloat($scope.filterParams.minCgpa);
    if ($scope.filterParams.status)  params.status = $scope.filterParams.status;

    ApiService.getDriveApplicants($scope.selectedDrive.driveId || $scope.selectedDrive.id, params).then(function(res) {
      $scope.applicants = res.data.data || [];
    }).catch(function() {
      ToastService.error('Failed to load applicants.');
    });
  };

  $scope.updateStatus = function(app, toStatus) {
    ApiService.updateApplicantStatus(app.applicationId || app.id, { toStatus: toStatus, remarks: 'Candidate advanced by recruiter' })
      .then(function() {
        ToastService.success('Candidate status updated to ' + toStatus);
        $scope.loadApplicants();
      })
      .catch(function(err) {
        var msg = (err.data && (err.data.message || err.data.error)) || 'Status update failed.';
        ToastService.error(msg);
      });
  };

  $scope.openRoundModal = function(app) {
    $scope.roundModal.applicant = app;
    $scope.roundModal.roundNo = 1;
    $scope.roundModal.outcome = 'PASSED';
    $scope.roundModal.remarks = '';
    $scope.roundModal.show = true;
  };

  $scope.saveRoundResult = function() {
    if (!$scope.roundModal.applicant) return;
    var req = {
      roundNo: parseInt($scope.roundModal.roundNo, 10),
      outcome: $scope.roundModal.outcome,
      remarks: ($scope.roundModal.remarks || '').trim()
    };

    ApiService.recordRoundResult($scope.roundModal.applicant.applicationId || $scope.roundModal.applicant.id, req)
      .then(function() {
        ToastService.success('Round ' + req.roundNo + ' result recorded!');
        $scope.roundModal.show = false;
        $scope.loadApplicants();
      })
      .catch(function(err) {
        var msg = (err.data && (err.data.message || err.data.error)) || 'Failed to record round outcome.';
        ToastService.error(msg);
      });
  };

  $scope.openSubmitFinalListModal = function() {
    if (!$scope.selectedDrive) return;
    $scope.confirmModal = {
      show: true,
      title: 'Submit Final Selection List to TPO',
      message: 'Are you sure you want to finalize and submit the list of selected candidates for ' + $scope.selectedDrive.jobRole + ' to the Training & Placement Office? TPO will verify and issue official offers.',
      onConfirm: function() {
        ApiService.submitFinalList($scope.selectedDrive.driveId || $scope.selectedDrive.id)
          .then(function() {
            ToastService.success('Final selection list submitted to TPO successfully!');
            $scope.confirmModal.show = false;
            $scope.loadApplicants();
          })
          .catch(function(err) {
            var msg = (err.data && (err.data.message || err.data.error)) || 'Submission failed.';
            ToastService.error(msg);
          });
      }
    };
  };

  $scope.getExportUrl = function() {
    if (!$scope.selectedDrive) return '#';
    return ApiService.exportApplicantsCsvUrl($scope.selectedDrive.driveId || $scope.selectedDrive.id);
  };

  $scope.getResumeUrl = function(path) {
    return ApiService.getResumeUrl(path);
  };

  $scope.loadDrives();
}]);
