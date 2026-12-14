import { useLocalSearchParams, useRouter } from 'expo-router';
import { useEffect, useState } from 'react';
import { Alert } from 'react-native';

import { QuestionForm, type QuestionFormValue } from '@/src/components/QuestionForm';
import { Screen, Title } from '@/src/components/ui';
import { getQuestion, updateQuestion } from '@/src/db/repos/questions';

export default function EditQuestionScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const router = useRouter();
  const [form, setForm] = useState<QuestionFormValue | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    (async () => {
      const q = await getQuestion(Number(id));
      if (!q) return;
      setForm({
        subject: q.subject,
        stem: q.stem,
        correctAnswer: q.correctAnswer || '',
        studentAnswer: q.studentAnswer || '',
        mistakeNote: q.mistakeNote || '',
        knowledgeTags: q.knowledgeTags.join(', '),
        imageUri: q.imageUri,
      });
    })();
  }, [id]);

  if (!form) {
    return (
      <Screen>
        <Title>加载中…</Title>
      </Screen>
    );
  }

  const onSave = async () => {
    if (!form.stem.trim()) {
      Alert.alert('请填写题干');
      return;
    }
    setBusy(true);
    try {
      const tags = form.knowledgeTags
        .split(/[,，]/)
        .map((t) => t.trim())
        .filter(Boolean);
      await updateQuestion(Number(id), {
        subject: form.subject,
        stem: form.stem,
        correctAnswer: form.correctAnswer,
        studentAnswer: form.studentAnswer,
        mistakeNote: form.mistakeNote,
        knowledgeTags: tags,
        imageUri: form.imageUri,
      });
      router.back();
    } catch (e) {
      Alert.alert('保存失败', e instanceof Error ? e.message : '未知错误');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Screen>
      <Title>编辑错题</Title>
      <QuestionForm
        value={form}
        onChange={setForm}
        onSubmit={onSave}
        submitLabel="保存修改"
        loading={busy}
      />
    </Screen>
  );
}
