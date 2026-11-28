import React, { useState, useEffect, useRef } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  Animated,
  Easing,
} from 'react-native';

export default function OTPVerifyScreen({ route, navigation }: any) {
  const [timer, setTimer] = useState(30);

  // 1. Entrance animation values
  const cardScale = useRef(new Animated.Value(0.92)).current;
  const cardOpacity = useRef(new Animated.Value(0)).current;
  const cardTranslateY = useRef(new Animated.Value(24)).current;

  // 2. Pulse badge rotation & scale
  const spinValue = useRef(new Animated.Value(0)).current;
  const pulseBadgeScale = useRef(new Animated.Value(0.4)).current;
  const pulseBadgeOpacity = useRef(new Animated.Value(0)).current;
  const liveDotPing = useRef(new Animated.Value(1)).current;

  // 3. Staggered OTP boxes animation (6 boxes)
  const otpAnimValues = useRef([
    new Animated.Value(0),
    new Animated.Value(0),
    new Animated.Value(0),
    new Animated.Value(0),
    new Animated.Value(0),
    new Animated.Value(0),
  ]).current;

  useEffect(() => {
    // Timer countdown
    if (timer > 0) {
      const id = setTimeout(() => setTimer(timer - 1), 1000);
      return () => clearTimeout(id);
    }
  }, [timer]);

  useEffect(() => {
    // Continuous subtle rotating accent ring
    Animated.loop(
      Animated.timing(spinValue, {
        toValue: 1,
        duration: 14000,
        easing: Easing.linear,
        useNativeDriver: true,
      })
    ).start();

    // Continuous live pulse dot ping
    Animated.loop(
      Animated.sequence([
        Animated.timing(liveDotPing, {
          toValue: 1.4,
          duration: 900,
          useNativeDriver: true,
        }),
        Animated.timing(liveDotPing, {
          toValue: 1.0,
          duration: 900,
          useNativeDriver: true,
        }),
      ])
    ).start();

    // Card entrance animation sequence
    Animated.parallel([
      Animated.timing(cardOpacity, {
        toValue: 1,
        duration: 450,
        useNativeDriver: true,
      }),
      Animated.spring(cardScale, {
        toValue: 1,
        friction: 7,
        tension: 80,
        useNativeDriver: true,
      }),
      Animated.timing(cardTranslateY, {
        toValue: 0,
        duration: 450,
        useNativeDriver: true,
      }),
    ]).start();

    // Badge pop-in
    Animated.sequence([
      Animated.delay(150),
      Animated.parallel([
        Animated.timing(pulseBadgeOpacity, {
          toValue: 1,
          duration: 350,
          useNativeDriver: true,
        }),
        Animated.spring(pulseBadgeScale, {
          toValue: 1,
          friction: 6,
          tension: 90,
          useNativeDriver: true,
        }),
      ]),
    ]).start();

    // Staggered box entrance
    const boxAnimations = otpAnimValues.map((anim, index) => {
      return Animated.timing(anim, {
        toValue: 1,
        duration: 300,
        delay: 250 + index * 65,
        useNativeDriver: true,
      });
    });
    Animated.parallel(boxAnimations).start();
  }, []);

  const spin = spinValue.interpolate({
    inputRange: [0, 1],
    outputRange: ['0deg', '360deg'],
  });

  const isClinic = route.params?.role === 'clinic';
  const digits = ['4', '8', '2', '1', '9', '0'];

  return (
    <View style={styles.container}>
      {/* Background Soft Glows */}
      <View style={styles.topRightGlow} />
      <View style={styles.bottomLeftGlow} />

      <Animated.View
        style={[
          styles.contentCard,
          {
            opacity: cardOpacity,
            transform: [{ scale: cardScale }, { translateY: cardTranslateY }],
          },
        ]}
      >
        {/* Animated Clinical Verified Badge */}
        <Animated.View
          style={[
            styles.badgeWrapper,
            {
              opacity: pulseBadgeOpacity,
              transform: [{ scale: pulseBadgeScale }],
            },
          ]}
        >
          {/* Rotating dashed ring */}
          <Animated.View style={[styles.rotatingRing, { transform: [{ rotate: spin }] }]} />

          {/* Center Icon Circle */}
          <View style={styles.centerIconCircle}>
            <Text style={styles.centerIconText}>{isClinic ? '🏥' : '🛡️'}</Text>
          </View>

          {/* Pulsing Live Dot */}
          <Animated.View
            style={[
              styles.liveDot,
              {
                transform: [{ scale: liveDotPing }],
              },
            ]}
          />
        </Animated.View>

        <Text style={styles.title}>{isClinic ? 'Clinic Staff Verification' : 'Verify your phone'}</Text>
        <Text style={styles.subtitle}>
          {isClinic
            ? `Enter staff security PIN sent to terminal ${route.params?.phone || 'DOC-4921'}`
            : `We have sent a 6-digit verification code to `}
          {!isClinic && <Text style={styles.phoneHighlight}>{route.params?.phone || '+91 98765 43210'}</Text>}
        </Text>

        {/* Staggered Animated OTP Inputs */}
        <View style={styles.inputContainer}>
          {digits.map((val, i) => {
            const anim = otpAnimValues[i];
            const translateY = anim.interpolate({
              inputRange: [0, 1],
              outputRange: [18, 0],
            });
            const scale = anim.interpolate({
              inputRange: [0, 1],
              outputRange: [0.75, 1],
            });

            return (
              <Animated.View
                key={i}
                style={{
                  opacity: anim,
                  transform: [{ translateY }, { scale }],
                }}
              >
                <TextInput
                  style={styles.input}
                  keyboardType="number-pad"
                  maxLength={1}
                  defaultValue={val}
                />
              </Animated.View>
            );
          })}
        </View>

        <TouchableOpacity
          style={styles.verifyBtn}
          onPress={() => navigation.navigate(isClinic ? 'ClinicDone' : 'PatientDone')}
        >
          <Text style={styles.btnText}>{isClinic ? 'Verify & Open Terminal →' : 'Verify & Continue →'}</Text>
        </TouchableOpacity>

        <Text style={styles.timerText}>
          {timer > 0 ? `Resend SMS in 00:${timer < 10 ? '0' + timer : timer}s` : 'Resend SMS'}
        </Text>
      </Animated.View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F0F6FC', // Calming light blue
    padding: 20,
    justifyContent: 'center',
    alignItems: 'center',
    overflow: 'hidden',
  },
  topRightGlow: {
    position: 'absolute',
    top: -60,
    right: -60,
    width: 260,
    height: 260,
    borderRadius: 130,
    backgroundColor: 'rgba(14, 165, 233, 0.15)',
  },
  bottomLeftGlow: {
    position: 'absolute',
    bottom: -60,
    left: -40,
    width: 240,
    height: 240,
    borderRadius: 120,
    backgroundColor: 'rgba(56, 189, 248, 0.12)',
  },
  contentCard: {
    width: '100%',
    maxWidth: 420,
    backgroundColor: '#FFFFFF',
    borderRadius: 26,
    paddingHorizontal: 26,
    paddingVertical: 32,
    borderWidth: 1,
    borderColor: '#D3E3F2',
    shadowColor: '#0284C7',
    shadowOffset: { width: 0, height: 8 },
    shadowOpacity: 0.1,
    shadowRadius: 22,
    elevation: 5,
    alignItems: 'center',
  },
  badgeWrapper: {
    width: 72,
    height: 72,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 20,
    position: 'relative',
  },
  rotatingRing: {
    position: 'absolute',
    width: 70,
    height: 70,
    borderRadius: 35,
    borderWidth: 2,
    borderColor: '#0284C7',
    borderStyle: 'dashed',
  },
  centerIconCircle: {
    width: 50,
    height: 50,
    borderRadius: 25,
    backgroundColor: '#0284C7',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#0284C7',
    shadowOpacity: 0.3,
    shadowRadius: 10,
    elevation: 3,
  },
  centerIconText: {
    fontSize: 22,
    color: '#FFFFFF',
  },
  liveDot: {
    position: 'absolute',
    top: 3,
    right: 3,
    width: 10,
    height: 10,
    borderRadius: 5,
    backgroundColor: '#0EA5E9',
    borderWidth: 1.5,
    borderColor: '#FFFFFF',
  },
  title: {
    fontSize: 24,
    color: '#0F172A',
    fontWeight: '800',
    marginBottom: 6,
    textAlign: 'center',
  },
  subtitle: {
    fontSize: 13,
    color: '#64748B',
    marginBottom: 26,
    textAlign: 'center',
    lineHeight: 18,
    paddingHorizontal: 12,
  },
  phoneHighlight: {
    color: '#0284C7',
    fontWeight: 'bold',
  },
  inputContainer: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: 8,
    marginBottom: 30,
    width: '100%',
  },
  input: {
    width: 45,
    height: 54,
    backgroundColor: '#F8FAFC',
    borderRadius: 12,
    color: '#0284C7',
    fontSize: 22,
    fontWeight: 'bold',
    textAlign: 'center',
    borderWidth: 1.5,
    borderColor: '#BAE6FD',
  },
  verifyBtn: {
    width: '100%',
    backgroundColor: '#0284C7',
    paddingVertical: 14,
    borderRadius: 12,
    alignItems: 'center',
    shadowColor: '#0284C7',
    shadowOpacity: 0.25,
    shadowRadius: 10,
    elevation: 3,
  },
  btnText: {
    color: '#FFFFFF',
    fontSize: 15,
    fontWeight: '700',
  },
  timerText: {
    color: '#64748B',
    textAlign: 'center',
    marginTop: 18,
    fontSize: 13,
  },
});
