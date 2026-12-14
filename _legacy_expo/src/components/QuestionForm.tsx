import { Image, ScrollView, StyleSheet, View } from 'react-native';

import type { Subject } from '@/src/types';
import { SUBJECT_LABELS } from '@/src/types';
import { colors } from '@/src/theme/colors';

import { Button, Chip, Field } from './ui';

export type QuestionFormValue = {
  subject: Subject;
  stem: string;
  correctAnswer: string;
  studentAnswer: string;
  mistakeNote: string;
  knowledgeTags: string;
  imageUri: string | null;
};

export function QuestionForm({
  value,
  onChange,
  onSubmit,
  submitLabel,
  loading,
  extraActions,
}: {
  value: QuestionFormValue;
  onChange: (next: QuestionFormValue) => void;
  onSubmit: () => void;
  submitLabel: string;
  loading?: boolean;
  extraActions?: React.ReactNode;
}) {
  return (
    <ScrollView contentContainerStyle={styles.wrap} keyboardShouldPersistTaps="handled">
      {value.imageUri ? (
        <Image source={{ uri: value.imageUri }} style={styles.image} resizeMode="cover" />
      ) : null}

      <View style={styles.row}>
        {(Object.keys(SUBJECT_LABELS) as Subject[]).map((s) => (
          <Chip
            key={s}
            label={SUBJECT_LABELS[s]}
            active={value.subject === s}
            color={colors[s]}
            onPress={() => onChange({ ...value, subject: s })}
          />
        ))}
      </View>

      <Field
        label="题干"
        value={value.stem}
        onChangeText={(stem) => onChange({ ...value, stem })}
        multiline
        placeholder="输入或确认题目内容"
      />
      <Field
        label="正确答案"
        value={value.correctAnswer}
        onChangeText={(correctAnswer) => onChange({ ...value, correctAnswer })}
        placeholder="可选"
      />
      <Field
        label="我的错误答案"
        value={value.studentAnswer}
        onChangeText={(studentAnswer) => onChange({ ...value, studentAnswer })}
        placeholder="可选"
      />
      <Field
        label="错因备注"
        value={value.mistakeNote}
        onChangeText={(mistakeNote) => onChange({ ...value, mistakeNote })}
        multiline
        placeholder="例如：漏看单位 / 主谓一致"
      />
      <Field
        label="知识点（逗号分隔）"
        value={value.knowledgeTags}
        onChangeText={(knowledgeTags) => onChange({ ...value, knowledgeTags })}
        placeholder="小数乘法, 两步应用题"
      />

      <Button label={submitLabel} onPress={onSubmit} loading={loading} />
      {extraActions}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  wrap: {
    paddingBottom: 40,
    gap: 4,
  },
  row: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
    marginBottom: 14,
  },
  image: {
    width: '100%',
    height: 200,
    borderRadius: 14,
    marginBottom: 14,
    backgroundColor: colors.border,
  },
});
