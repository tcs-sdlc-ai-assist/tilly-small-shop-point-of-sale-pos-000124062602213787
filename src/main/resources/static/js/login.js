(function () {
    'use strict';

    var pin = '';
    var maxLength = 6;
    var isSubmitting = false;

    var dots = document.querySelectorAll('#pinDisplay .pin-dot');
    var errorMsg = document.getElementById('errorMsg');
    var enterBtn = document.getElementById('enterBtn');
    var backspaceBtn = document.getElementById('backspaceBtn');
    var pinDisplay = document.getElementById('pinDisplay');

    function updateDisplay() {
        for (var i = 0; i < dots.length; i++) {
            if (i < pin.length) {
                dots[i].classList.remove('empty');
                dots[i].classList.add('filled');
            } else {
                dots[i].classList.remove('filled');
                dots[i].classList.add('empty');
            }
        }
        pinDisplay.setAttribute('aria-label', 'PIN entry: ' + pin.length + ' of ' + maxLength + ' digits entered');
    }

    function showError(message) {
        errorMsg.textContent = message;
        errorMsg.classList.remove('hidden');
        pinDisplay.classList.add('shake');
        setTimeout(function () {
            pinDisplay.classList.remove('shake');
        }, 400);
    }

    function hideError() {
        errorMsg.textContent = '';
        errorMsg.classList.add('hidden');
    }

    function handleDigit(digit) {
        if (isSubmitting) return;
        if (pin.length >= maxLength) return;
        hideError();
        pin += digit;
        updateDisplay();
    }

    function handleBackspace() {
        if (isSubmitting) return;
        if (pin.length === 0) return;
        hideError();
        pin = pin.slice(0, -1);
        updateDisplay();
    }

    function handleEnter() {
        if (isSubmitting) return;
        if (pin.length < 4) {
            showError('PIN must be at least 4 digits');
            return;
        }

        isSubmitting = true;
        enterBtn.disabled = true;
        enterBtn.classList.add('opacity-60');

        fetch('/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify({ pin: pin })
        })
        .then(function (res) {
            if (res.ok) {
                return res.json().then(function (data) {
                    window.location.href = '/register';
                });
            } else {
                return res.json().then(function (data) {
                    showError(data.message || 'Invalid PIN. Please try again.');
                    pin = '';
                    updateDisplay();
                }).catch(function () {
                    showError('Invalid PIN. Please try again.');
                    pin = '';
                    updateDisplay();
                });
            }
        })
        .catch(function () {
            showError('Connection error. Please try again.');
            pin = '';
            updateDisplay();
        })
        .finally(function () {
            isSubmitting = false;
            enterBtn.disabled = false;
            enterBtn.classList.remove('opacity-60');
        });
    }

    // Digit button listeners
    var digitBtns = document.querySelectorAll('[data-digit]');
    for (var i = 0; i < digitBtns.length; i++) {
        digitBtns[i].addEventListener('click', function () {
            handleDigit(this.getAttribute('data-digit'));
        });
    }

    backspaceBtn.addEventListener('click', handleBackspace);
    enterBtn.addEventListener('click', handleEnter);

    // Keyboard support
    document.addEventListener('keydown', function (e) {
        if (e.key >= '0' && e.key <= '9') {
            handleDigit(e.key);
        } else if (e.key === 'Backspace') {
            e.preventDefault();
            handleBackspace();
        } else if (e.key === 'Enter') {
            e.preventDefault();
            handleEnter();
        }
    });

    updateDisplay();
})();
