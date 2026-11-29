// register.ctrl.js
angular.module('pmpApp')
.controller('RegisterCtrl', ['$scope', 'ApiService', '$location', 'ToastService',
function($scope, ApiService, $location, ToastService) {
  $scope.tab = 'student';
  $scope.loading = false;
  $scope.showPassword = false;
  $scope.error = '';
  $scope.success = '';

  $scope.student = {
    name: '',
    email: '',
    password: '',
    rollNo: '',
    branch: 'CSE',
    cgpa: 8.0,
    gradYear: 2026,
    activeBacklogs: 0
  };

  $scope.company = {
    companyName: '',
    email: '',
    password: '',
    contactPerson: '',
    phone: '',
    industry: 'IT/Software',
    website: ''
  };

  $scope.toggleShowPassword = function() {
    $scope.showPassword = !$scope.showPassword;
  };

  function isValidEmail(email) {
    var re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return re.test(email);
  }

  function extractError(e) {
    if (e.data && e.data.validationErrors) {
      var msgs = [];
      for (var f in e.data.validationErrors) {
        msgs.push(e.data.validationErrors[f]);
      }
      return msgs.join(' | ');
    }
    return (e.data && (e.data.message || e.data.error)) || 'Registration failed.';
  }

  $scope.registerStudent = function() {
    $scope.error = '';
    $scope.success = '';

    var payload = {
      name: ($scope.student.name || '').trim(),
      email: ($scope.student.email || '').trim().toLowerCase(),
      password: ($scope.student.password || '').trim(),
      rollNo: ($scope.student.rollNo || '').trim().toUpperCase(),
      branch: ($scope.student.branch || 'CSE').trim().toUpperCase(),
      cgpa: parseFloat($scope.student.cgpa),
      gradYear: parseInt($scope.student.gradYear, 10),
      activeBacklogs: parseInt($scope.student.activeBacklogs || 0, 10)
    };

    // Client-side validations
    if (!payload.name) {
      $scope.error = 'Full name is required.';
      return;
    }
    if (!isValidEmail(payload.email)) {
      $scope.error = 'Please enter a valid email address.';
      return;
    }
    if (!payload.password || payload.password.length < 6) {
      $scope.error = 'Password must be at least 6 characters long.';
      return;
    }
    if (!payload.rollNo) {
      $scope.error = 'Roll number is required.';
      return;
    }
    if (isNaN(payload.cgpa) || payload.cgpa < 0 || payload.cgpa > 10) {
      $scope.error = 'CGPA must be a valid number between 0.0 and 10.0.';
      return;
    }
    if (isNaN(payload.gradYear) || payload.gradYear < 2020) {
      $scope.error = 'Graduation year must be 2020 or later.';
      return;
    }
    if (isNaN(payload.activeBacklogs) || payload.activeBacklogs < 0) {
      $scope.error = 'Backlogs cannot be negative.';
      return;
    }

    $scope.loading = true;

    ApiService.regStudent(payload)
      .then(function() {
        $scope.success = 'Registration successful! Your account is submitted for TPO verification.';
        ToastService.success('Registered successfully! Please log in.');
        setTimeout(function() {
          $location.path('/login');
          $scope.$apply();
        }, 1600);
      })
      .catch(function(e) {
        $scope.error = extractError(e);
        ToastService.error($scope.error);
      })
      .finally(function() {
        $scope.loading = false;
      });
  };

  $scope.registerCompany = function() {
    $scope.error = '';
    $scope.success = '';

    var payload = {
      companyName: ($scope.company.companyName || '').trim(),
      email: ($scope.company.email || '').trim().toLowerCase(),
      password: ($scope.company.password || '').trim(),
      contactPerson: ($scope.company.contactPerson || '').trim(),
      phone: ($scope.company.phone || '').trim(),
      industry: ($scope.company.industry || '').trim(),
      website: ($scope.company.website || '').trim()
    };

    if (!payload.companyName) {
      $scope.error = 'Company name is required.';
      return;
    }
    if (!isValidEmail(payload.email)) {
      $scope.error = 'Please enter a valid work email address.';
      return;
    }
    if (!payload.password || payload.password.length < 6) {
      $scope.error = 'Password must be at least 6 characters long.';
      return;
    }
    if (!payload.contactPerson) {
      $scope.error = 'Contact person / HR name is required.';
      return;
    }
    if (!payload.phone) {
      $scope.error = 'Contact phone number is required.';
      return;
    }
    if (!payload.industry) {
      $scope.error = 'Industry domain is required.';
      return;
    }

    $scope.loading = true;

    ApiService.regCompany(payload)
      .then(function() {
        $scope.success = 'Recruiter registration successful! Awaiting TPO administrator approval.';
        ToastService.success('Registered! Awaiting TPO approval.');
        setTimeout(function() {
          $location.path('/login');
          $scope.$apply();
        }, 1600);
      })
      .catch(function(e) {
        $scope.error = extractError(e);
        ToastService.error($scope.error);
      })
      .finally(function() {
        $scope.loading = false;
      });
  };
}]);
