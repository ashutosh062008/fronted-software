// student.ctrl.js
angular.module('pmpApp')

// Student Dashboard Controller
.controller('StudentDashCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.profile = null;
  $scope.announcements = [];
  $scope.applications = [];
  $scope.selections = [];
  $scope.loading = true;

  $scope.init = function() {
    $scope.loading = true;
    ApiService.getStudentProfile().then(function(res) {
      $scope.profile = res.data.data;
    }).catch(function() {
      ToastService.error('Failed to load profile.');
    }).finally(function() {
      $scope.loading = false;
    });

    ApiService.getMyApplications().then(function(res) {
      $scope.applications = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getMySelections().then(function(res) {
      $scope.selections = res.data.data || [];
    }).catch(angular.noop);

    ApiService.getAnnouncements().then(function(res) {
      $scope.announcements = (res.data.data || []).slice(0, 5);
    }).catch(angular.noop);
  };

  $scope.init();
}])

// Student Drives Controller
.controller('StudentDrivesCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.drives = [];
  $scope.loading = true;
  $scope.searchKeyword = '';
  $scope.selectedBranch = 'ALL';

  $scope.loadDrives = function() {
    $scope.loading = true;
    ApiService.getStudentDrives().then(function(res) {
      $scope.drives = res.data.data || [];
    }).catch(function() {
      ToastService.error('Failed to load active drives.');
    }).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.filterDrives = function(d) {
    if ($scope.searchKeyword) {
      var kw = $scope.searchKeyword.toLowerCase().trim();
      var role = (d.jobRole || '').toLowerCase();
      var company = (d.companyName || '').toLowerCase();
      var loc = (d.location || '').toLowerCase();
      if (role.indexOf(kw) === -1 && company.indexOf(kw) === -1 && loc.indexOf(kw) === -1) {
        return false;
      }
    }
    if ($scope.selectedBranch !== 'ALL') {
      var branches = (d.eligibilityCriteria && d.eligibilityCriteria.allowedBranches) || '';
      if (branches.indexOf($scope.selectedBranch) === -1) {
        return false;
      }
    }
    return true;
  };

  $scope.apply = function(drive) {
    var driveId = drive.driveId || drive.id;
    if (!driveId) {
      ToastService.error('Invalid drive identifier.');
      return;
    }

    drive.applying = true;
    ApiService.applyToDrive(driveId)
      .then(function() {
        drive.applied = true;
        ToastService.success('Application submitted successfully for ' + drive.jobRole + '!');
      })
      .catch(function(err) {
        var msg = (err.data && (err.data.message || err.data.error)) || 'Failed to submit application.';
        ToastService.error(msg);
      })
      .finally(function() {
        drive.applying = false;
      });
  };

  $scope.loadDrives();
}])

// Student Applications & Offer Response Controller
.controller('StudentAppsCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.applications = [];
  $scope.selections = [];
  $scope.loading = true;
  $scope.activeTab = 'applications';

  // Modal dialog state (replaces window.confirm)
  $scope.confirmModal = {
    show: false,
    title: '',
    message: '',
    btnText: 'Confirm',
    btnClass: 'btn-danger',
    onConfirm: null
  };

  $scope.loadData = function() {
    $scope.loading = true;
    ApiService.getMyApplications().then(function(res) {
      $scope.applications = res.data.data || [];
    }).catch(function() {
      ToastService.error('Failed to load applications.');
    }).finally(function() {
      $scope.loading = false;
    });

    ApiService.getMySelections().then(function(res) {
      $scope.selections = res.data.data || [];
    }).catch(angular.noop);
  };

  $scope.openWithdrawModal = function(app) {
    var appId = app.applicationId || app.id;
    $scope.confirmModal = {
      show: true,
      title: 'Withdraw Application',
      message: 'Are you sure you want to withdraw your application for ' + app.jobRole + '? This action cannot be undone.',
      btnText: 'Yes, Withdraw',
      btnClass: 'btn-danger',
      onConfirm: function() {
        app.withdrawing = true;
        ApiService.withdrawApplication(appId)
          .then(function() {
            ToastService.success('Application withdrawn.');
            $scope.confirmModal.show = false;
            $scope.loadData();
          })
          .catch(function(err) {
            var msg = (err.data && (err.data.message || err.data.error)) || 'Withdrawal failed.';
            ToastService.error(msg);
          })
          .finally(function() {
            app.withdrawing = false;
          });
      }
    };
  };

  $scope.openOfferResponseModal = function(sel, response) {
    var selId = sel.selectionId || sel.id;
    var isAccept = (response === 'ACCEPTED');
    $scope.confirmModal = {
      show: true,
      title: isAccept ? 'Accept Placement Offer' : 'Decline Placement Offer',
      message: isAccept
        ? 'Congratulations! You are accepting the offer from ' + sel.companyName + ' for ' + sel.jobRole + ' (' + sel.packageLpa + ' LPA).'
        : 'Are you sure you want to decline the offer from ' + sel.companyName + '?',
      btnText: isAccept ? 'Confirm Acceptance' : 'Confirm Decline',
      btnClass: isAccept ? 'btn-success' : 'btn-danger',
      onConfirm: function() {
        sel.responding = true;
        ApiService.respondToOffer(selId, response)
          .then(function() {
            ToastService.success('Offer response (' + response + ') recorded successfully!');
            $scope.confirmModal.show = false;
            $scope.loadData();
          })
          .catch(function(err) {
            var msg = (err.data && (err.data.message || err.data.error)) || 'Response failed.';
            ToastService.error(msg);
          })
          .finally(function() {
            sel.responding = false;
          });
      }
    };
  };

  $scope.loadData();
}])

// Student Profile & Resume Controller
.controller('StudentProfileCtrl', ['$scope', 'ApiService', 'ToastService',
function($scope, ApiService, ToastService) {
  $scope.profile = null;
  $scope.loading = true;
  $scope.editMode = false;
  $scope.formData = { name: '' };
  $scope.resumeFile = null;
  $scope.uploadingResume = false;

  $scope.loadProfile = function() {
    $scope.loading = true;
    ApiService.getStudentProfile().then(function(res) {
      $scope.profile = res.data.data;
      $scope.formData.name = $scope.profile.name || ($scope.profile.firstName + ' ' + $scope.profile.lastName);
    }).catch(function() {
      ToastService.error('Failed to load profile.');
    }).finally(function() {
      $scope.loading = false;
    });
  };

  $scope.saveProfile = function() {
    var name = ($scope.formData.name || '').trim();
    if (!name) {
      ToastService.warning('Name cannot be blank.');
      return;
    }

    ApiService.updateStudentProfile({ name: name })
      .then(function(res) {
        $scope.profile = res.data.data;
        $scope.editMode = false;
        ToastService.success('Profile updated successfully.');
      })
      .catch(function(err) {
        var msg = (err.data && err.data.message) || 'Update failed.';
        ToastService.error(msg);
      });
  };

  $scope.uploadResume = function() {
    if (!$scope.resumeFile) {
      ToastService.warning('Please select a PDF file first.');
      return;
    }
    $scope.uploadingResume = true;
    ApiService.uploadResume($scope.resumeFile)
      .then(function(res) {
        $scope.profile = res.data.data;
        ToastService.success('Resume uploaded successfully!');
        $scope.resumeFile = null;
      })
      .catch(function(err) {
        var msg = (err.data && (err.data.message || err.data.error)) || 'Failed to upload resume (max 2MB PDF).';
        ToastService.error(msg);
      })
      .finally(function() {
        $scope.uploadingResume = false;
      });
  };

  $scope.getResumeUrl = function(path) {
    return ApiService.getResumeUrl(path);
  };

  $scope.loadProfile();
}]);
